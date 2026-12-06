"""Read store APIs before uploading; never publish when lookup fails."""

from http.client import HTTPException
import json
import os
from pathlib import Path
import re
import sys
from urllib.error import HTTPError
from urllib.parse import quote, urlencode
from urllib.request import Request, urlopen


def fetch_json(url, headers):
    request = Request(url, headers={"User-Agent": "DimensionalFluxMiner/release-check", **headers})
    try:
        with urlopen(request, timeout=30) as response:
            if not headers and response.status != 200:
                raise RuntimeError(f"Store lookup failed (HTTP {response.status}); upload stopped")
            return json.load(response)
    except HTTPError as error:
        raise RuntimeError(f"Store lookup failed (HTTP {error.code}); upload stopped") from None
    except (OSError, HTTPException, ValueError, RecursionError):
        raise RuntimeError("Store lookup failed; upload stopped") from None


def matches_name(value, publish_version):
    return isinstance(value, str) and value.removeprefix("v") == publish_version.removeprefix("v")


def matches_curseforge_file(versions, display, name, minecraft, publish_version, filename):
    return minecraft in versions and "NeoForge" in versions and (
        matches_name(display, publish_version) or name == filename)


def cfwidget_exists(project, minecraft, publish_version, filename):
    result = fetch_json(f"https://api.cfwidget.com/{project}", {})
    if not isinstance(result, dict) or type(result.get("id")) is not int or result["id"] != project:
        raise ValueError("Invalid CFWidget project")
    files = result.get("files")
    if not isinstance(files, list):
        raise ValueError("Invalid CFWidget file list")
    # Validate the whole response before trusting a match or an absence.
    for file in files:
        if (not isinstance(file, dict) or not isinstance(file.get("versions"), list)
                or not all(isinstance(value, str) for value in file["versions"])
                or not isinstance(file.get("display"), str)
                or not isinstance(file.get("name"), str)):
            raise ValueError("Invalid CFWidget file")
    return any(matches_curseforge_file(file["versions"], file["display"], file["name"],
                                      minecraft, publish_version, filename)
        for file in files)


def curse_tools_exists(project, minecraft, publish_version, filename):
    index = 0
    expected_total = None
    seen_ids = set()
    # CurseForge limits index + pageSize to 10,000.
    while index < 10_000:
        page_size = min(50, 10_000 - index)
        query = urlencode({"index": index, "pageSize": page_size})
        result = fetch_json(f"https://api.curse.tools/v1/cf/mods/{project}/files?{query}", {})
        if not isinstance(result, dict):
            raise ValueError("Invalid Curse Tools response")
        files, pagination = result.get("data"), result.get("pagination")
        if not isinstance(files, list) or not isinstance(pagination, dict):
            raise ValueError("Invalid Curse Tools file list or pagination")

        offset, size, count, total = (
            pagination.get(key) for key in ("index", "pageSize", "resultCount", "totalCount"))
        if (any(type(value) is not int for value in (offset, size, count, total))
                or offset != index or not 0 < size <= page_size or total < index
                or (expected_total is not None and total != expected_total)
                or count != len(files) or count != min(size, total - index)):
            raise ValueError("Inconsistent Curse Tools pagination")
        expected_total = total

        for file in files:
            if (not isinstance(file, dict) or type(file.get("id")) is not int or file["id"] <= 0
                    or file["id"] in seen_ids or type(file.get("modId")) is not int
                    or file["modId"] != project
                    or not isinstance(file.get("displayName"), str) or not file["displayName"].strip()
                    or not isinstance(file.get("fileName"), str) or not file["fileName"].strip()
                    or not isinstance(file.get("gameVersions"), list) or not file["gameVersions"]
                    or not all(isinstance(value, str) and value.strip() for value in file["gameVersions"])):
                raise ValueError("Invalid or repeated Curse Tools file")
            seen_ids.add(file["id"])

        if any(matches_curseforge_file(file["gameVersions"], file["displayName"], file["fileName"],
                                      minecraft, publish_version, filename)
               for file in files):
            return True
        index += count
        if index == total:
            return False
    raise ValueError("Curse Tools pagination exceeded the CurseForge API limit")


def curseforge_exists(project, minecraft, publish_version, filename):
    project_id = int(project)
    try:
        return cfwidget_exists(project_id, minecraft, publish_version, filename)
    except (RuntimeError, ValueError):
        pass
    try:
        return curse_tools_exists(project_id, minecraft, publish_version, filename)
    except (RuntimeError, ValueError) as error:
        raise RuntimeError(f"CurseForge lookup inconclusive. CFWidget and Curse Tools were tried. {error}") from None


def modrinth_exists(project, token, minecraft, publish_version, filename):
    query = urlencode({"loaders": json.dumps(["neoforge"]), "game_versions": json.dumps([minecraft]),
                       "include_changelog": "false"})
    versions = fetch_json(f"https://api.modrinth.com/v2/project/{quote(project, safe='')}/version?{query}",
                          {"Authorization": token})
    if not isinstance(versions, list):
        raise ValueError("Invalid Modrinth version list")
    for version in versions:
        if minecraft in version["game_versions"] and "neoforge" in version["loaders"] and (
                matches_name(version["version_number"], publish_version) or
                any(file["filename"] == filename for file in version["files"])):
            return True
    return False


def publication_plan(curseforge_id, modrinth_id, token, minecraft, version, mod_id):
    if not all((curseforge_id, modrinth_id, token, minecraft, version, mod_id)):
        raise ValueError("Missing store lookup configuration")
    if not curseforge_id.isdecimal() or not re.fullmatch(r"[A-Za-z0-9_-]+", modrinth_id):
        raise ValueError("Invalid store project ID")
    publish_version = f"v{version}+{minecraft}"
    filename = f"{mod_id}-{minecraft}-{version}.jar"
    # Finish both reads before emitting any outputs.
    curseforge = curseforge_exists(curseforge_id, minecraft, publish_version, filename)
    modrinth = modrinth_exists(modrinth_id, token, minecraft, publish_version, filename)
    return {"curseforge": not curseforge, "modrinth": not modrinth}


def main():
    properties = dict(line.split("=", 1) for line in Path("gradle.properties").read_text().splitlines()
                      if "=" in line and not line.startswith("#"))
    plan = publication_plan(
        os.environ.get("CURSEFORGE_ID", ""),
        *(os.environ.get(key, "") for key in ("MODRINTH_ID", "MODRINTH_TOKEN", "MINECRAFT", "VERSION")),
        properties["mod_id"])
    output = "".join(f"{store}={str(publish).lower()}\n" for store, publish in plan.items())
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as file:
        file.write(output)
    for store, publish in plan.items():
        print(f"{store}: {'missing; publish' if publish else 'already exists; skip'}")


if __name__ == "__main__":
    try:
        main()
    except (RuntimeError, ValueError, KeyError, OSError) as error:
        # Do not echo HTTP response bodies or authentication headers.
        reason = str(error) if isinstance(error, RuntimeError) else "Invalid store response or configuration."
        print(f"::error::Could not verify existing store versions. {reason} "
              "No upload was started.", file=sys.stderr)
        sys.exit(1)
