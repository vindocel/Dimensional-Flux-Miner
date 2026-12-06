"""Store lookup regression tests use mocked responses and never access accounts."""

import importlib.util
import io
import os
from pathlib import Path
import runpy
import tempfile
import unittest
from unittest.mock import patch
from urllib.error import HTTPError, URLError

SPEC = importlib.util.spec_from_file_location("published", Path(__file__).with_name("check-published.py"))
published = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(published)
MC = "1.21.1"
VERSION = "0.2.8"
NAME = "v0.2.8+1.21.1"
FILE = "dimensionalfluxminer-1.21.1-0.2.8.jar"


def cf_page(files, project=123):
    return {"id": project, "files": files}


def cf_file(name=NAME, filename=FILE, mc=MC, loader="NeoForge"):
    return {"display": name, "name": filename, "versions": [mc, loader]}


def curse_tools_page(files, index=0, total=None, size=1):
    return {"data": files, "pagination": {"index": index, "pageSize": size, "resultCount": len(files),
                                          "totalCount": len(files) if total is None else total}}


def curse_tools_file(file_id=1, name=NAME, filename=FILE, mc=MC, loader="NeoForge"):
    return {"id": file_id, "modId": 123, "displayName": name, "fileName": filename,
            "gameVersions": [mc, loader]}


def mr_version(name=NAME, filename=FILE, mc=MC, loader="neoforge"):
    return {"version_number": name, "game_versions": [mc], "loaders": [loader],
            "files": [{"filename": filename}]}


class PublishedChecks(unittest.TestCase):
    def plan(self, minecraft=MC):
        return published.publication_plan("123", "project", "token", minecraft, VERSION,
                                          "dimensionalfluxminer")

    @patch.object(published, "fetch_json")
    def test_both_missing(self, fetch):
        fetch.side_effect = [cf_page([]), []]
        self.assertEqual(self.plan(), {"curseforge": True, "modrinth": True})

    @patch.object(published, "fetch_json")
    def test_both_exist(self, fetch):
        fetch.side_effect = [cf_page([cf_file()]), [mr_version()]]
        self.assertEqual(self.plan(), {"curseforge": False, "modrinth": False})

    @patch.object(published, "fetch_json")
    def test_only_modrinth_missing(self, fetch):
        fetch.side_effect = [cf_page([cf_file()]), []]
        self.assertEqual(self.plan(), {"curseforge": False, "modrinth": True})

    @patch.object(published, "fetch_json")
    def test_only_curseforge_missing(self, fetch):
        fetch.side_effect = [cf_page([]), [mr_version()]]
        self.assertEqual(self.plan(), {"curseforge": True, "modrinth": False})

    @patch.object(published, "fetch_json")
    def test_legacy_display_name_uses_filename(self, fetch):
        fetch.side_effect = [cf_page([cf_file(name="Dimensional Flux Miner 0.2.8")]),
                             [mr_version(name="older-title")]]
        self.assertEqual(self.plan(), {"curseforge": False, "modrinth": False})

    @patch.object(published, "fetch_json")
    def test_names_without_v(self, fetch):
        fetch.side_effect = [cf_page([cf_file(name=NAME[1:], filename="other.jar")]),
                             [mr_version(name=NAME[1:], filename="other.jar")]]
        self.assertEqual(self.plan(), {"curseforge": False, "modrinth": False})

    @patch.object(published, "fetch_json")
    def test_other_minecraft_or_loader_does_not_match(self, fetch):
        fetch.side_effect = [cf_page([cf_file(mc="26.3")]), [mr_version(loader="fabric")]]
        self.assertEqual(self.plan(), {"curseforge": True, "modrinth": True})

    @patch.object(published, "fetch_json")
    def test_other_channel_does_not_match(self, fetch):
        fetch.side_effect = [cf_page([cf_file(name="v0.2.8-beta.1+1.21.1", filename="beta.jar")]),
                             [mr_version(name="v0.2.8-beta.1+1.21.1", filename="beta.jar")]]
        self.assertEqual(self.plan(), {"curseforge": True, "modrinth": True})

    @patch.object(published, "fetch_json")
    def test_cfwidget_public_endpoint_without_credentials(self, fetch):
        fetch.side_effect = [cf_page([cf_file()]), []]
        self.assertEqual(self.plan(), {"curseforge": False, "modrinth": True})
        self.assertEqual(fetch.call_args_list[0].args, ("https://api.cfwidget.com/123", {}))
        self.assertEqual(fetch.call_count, 2)
        self.assertTrue(fetch.call_args.args[0].startswith("https://api.modrinth.com/"))

    @patch.object(published, "fetch_json")
    def test_wrong_curseforge_loader_does_not_match(self, fetch):
        fetch.side_effect = [cf_page([cf_file(loader="Forge")]), []]
        self.assertEqual(self.plan(), {"curseforge": True, "modrinth": True})

    @patch.object(published, "fetch_json")
    def test_modrinth_failure_does_not_produce_plan(self, fetch):
        fetch.side_effect = [cf_page([]), RuntimeError("unavailable")]
        with self.assertRaises(RuntimeError):
            self.plan()

    @patch.object(published, "fetch_json")
    def test_invalid_cfwidget_response_uses_fallback(self, fetch):
        for response in (None, {}, {"id": 123}, cf_page([], project=456), cf_page([], project=123.0),
                         cf_page({}), cf_page([{}]), cf_page([cf_file(), {}]),
                         cf_page([{**cf_file(), "versions": "1.21.1"}])):
            with self.subTest(response=response):
                fetch.side_effect = [response, curse_tools_page([curse_tools_file()]), []]
                self.assertEqual(self.plan(), {"curseforge": False, "modrinth": True})

    @patch.object(published, "urlopen")
    def test_pending_http_network_and_invalid_json_use_fallback(self, request):
        fallback_body = b'{"data":[],"pagination":{"index":0,"pageSize":50,"resultCount":0,"totalCount":0}}'

        def respond(req, *, timeout):
            self.assertEqual(timeout, 30)
            self.assertIsNone(req.get_header("Authorization"))
            if req.host == "api.curse.tools":
                body, status = fallback_body, 200
            else:
                self.assertEqual(req.host, "api.cfwidget.com")
                if isinstance(failure, Exception):
                    raise failure
                if isinstance(failure, bytes):
                    body, status = failure, 200
                else:
                    body, status = b'{"id":123,"files":[]}', failure
            response = io.BytesIO(body)
            response.status = status
            return response

        request.side_effect = respond
        for failure in (202, HTTPError("https://example.test", 503, "private", {}, None),
                        TimeoutError(), URLError("private"), ConnectionResetError(), b"{"):
            with self.subTest(failure=failure):
                request.reset_mock()
                self.assertFalse(published.curseforge_exists("123", MC, NAME, FILE))
                self.assertEqual([call.args[0].host for call in request.call_args_list],
                                 ["api.cfwidget.com", "api.curse.tools"])

    @patch.object(published, "fetch_json")
    def test_fallback_finds_match_on_later_page_for_each_target(self, fetch):
        for minecraft in (MC, "26.1.2", "26.3"):
            with self.subTest(minecraft=minecraft):
                other = "26.3" if minecraft == MC else MC
                name = f"v{VERSION}+{minecraft}"
                filename = f"dimensionalfluxminer-{minecraft}-{VERSION}.jar"
                for display, jar in ((name[1:], "old.jar"), ("Old display name", filename)):
                    fetch.reset_mock()
                    fetch.side_effect = [
                        RuntimeError("unavailable"),
                        curse_tools_page([curse_tools_file(mc=other, name=name, filename=filename)], total=3),
                        curse_tools_page([curse_tools_file(2, name=display, filename=jar, mc=minecraft)],
                                         index=1, total=3),
                        [],
                    ]
                    self.assertEqual(self.plan(minecraft), {"curseforge": False, "modrinth": True})
                    for index in (0, 1):
                        self.assertEqual(fetch.call_args_list[index + 1].args, (
                            f"https://api.curse.tools/v1/cf/mods/123/files?index={index}&pageSize=50", {}))
                    self.assertEqual(fetch.call_count, 4)

    @patch.object(published, "fetch_json")
    def test_fallback_confirms_absence_after_checking_all_pages(self, fetch):
        fetch.side_effect = [
            RuntimeError("unavailable"),
            curse_tools_page([curse_tools_file(mc="26.3"), curse_tools_file(2, loader="Forge")],
                             total=3, size=2),
            curse_tools_page([curse_tools_file(3, name=f"v{VERSION}-beta.1+{MC}",
                                               filename=f"dimensionalfluxminer-{MC}-{VERSION}-beta.1.jar")],
                             index=2, total=3, size=2),
            [mr_version()],
        ]
        self.assertEqual(self.plan(), {"curseforge": True, "modrinth": False})
        self.assertIn("?index=2&", fetch.call_args_list[2].args[0])
        self.assertEqual(fetch.call_count, 4)

    @patch.object(published, "fetch_json")
    def test_invalid_fallback_data_stops_upload_even_with_match(self, fetch):
        for fields in ({"id": True}, {"id": 0}, {"modId": 456}, {"modId": 123.0},
                       {"displayName": None}, {"fileName": ""}, {"gameVersions": "NeoForge"},
                       {"gameVersions": []}, {"gameVersions": [MC, False]}):
            with self.subTest(fields=fields):
                fetch.reset_mock()
                fetch.side_effect = [None, curse_tools_page([
                    curse_tools_file(), {**curse_tools_file(2), **fields}], size=2)]
                with self.assertRaisesRegex(RuntimeError, "CFWidget and Curse Tools"):
                    self.plan()
                self.assertEqual(fetch.call_count, 2)

    @patch.object(published, "fetch_json")
    def test_inconsistent_later_page_stops_upload(self, fetch):
        valid = curse_tools_page([curse_tools_file(2)], index=1, total=3)
        for page in (RuntimeError("unavailable"), None, {"data": []},
                     curse_tools_page([], index=1, total=2),
                     curse_tools_page([curse_tools_file()], index=1, total=2),
                     *({**valid, "pagination": {**valid["pagination"], **fields}}
                       for fields in ({"index": 0}, {"pageSize": 0}, {"pageSize": 51},
                                      {"resultCount": True}, {"resultCount": 0}, {"totalCount": 0},
                                      {"totalCount": 2}, {"pageSize": 2}))):
            with self.subTest(page=page):
                fetch.reset_mock()
                fetch.side_effect = [None, curse_tools_page([curse_tools_file(mc="26.1.2")], total=3), page]
                with self.assertRaisesRegex(RuntimeError, "CFWidget and Curse Tools"):
                    self.plan()
                self.assertEqual(fetch.call_count, 3)

    @patch("urllib.request.urlopen")
    def test_both_providers_fail_without_writing_outputs(self, request):
        request.side_effect = [HTTPError("https://example.test", 503, "private body", {}, None),
                               TimeoutError("private network error")]
        with tempfile.TemporaryDirectory(prefix="dfm-store-check-") as folder:
            output = Path(folder) / "outputs.txt"
            output.write_text("existing=keep\n", encoding="utf-8")
            env = {"CURSEFORGE_ID": "123", "MODRINTH_ID": "project", "MODRINTH_TOKEN": "private-token",
                   "MINECRAFT": MC, "VERSION": VERSION, "GITHUB_OUTPUT": str(output)}
            with patch.dict(os.environ, env, clear=True), patch("sys.stderr", new_callable=io.StringIO) as stderr:
                with self.assertRaises(SystemExit) as error:
                    runpy.run_path(str(SPEC.origin), run_name="__main__")
            self.assertEqual(error.exception.code, 1)
            self.assertEqual(output.read_text(encoding="utf-8"), "existing=keep\n")
            self.assertIn("CFWidget and Curse Tools", stderr.getvalue())
            self.assertNotIn("private", stderr.getvalue())
        self.assertEqual([call.args[0].host for call in request.call_args_list],
                         ["api.cfwidget.com", "api.curse.tools"])

    @patch.object(published, "fetch_json")
    def test_missing_configuration_never_queries(self, fetch):
        with self.assertRaises(ValueError):
            published.publication_plan("", "project", "token", MC, VERSION, "dimensionalfluxminer")
        fetch.assert_not_called()

    @patch.object(published, "urlopen")
    def test_http_error_does_not_expose_token_or_body(self, request):
        request.side_effect = HTTPError("https://example.test", 401, "private response", {}, None)
        with self.assertRaisesRegex(RuntimeError, "HTTP 401") as error:
            published.fetch_json("https://example.test", {"Authorization": "private-token"})
        self.assertNotIn("private", str(error.exception))

    @patch.object(published, "publication_plan")
    @patch("builtins.print")
    def test_cfwidget_needs_no_curseforge_secret(self, printing, plan):
        plan.return_value = {"curseforge": False, "modrinth": True}
        with tempfile.TemporaryDirectory(prefix="dfm-store-check-") as folder:
            output = Path(folder) / "outputs.txt"
            with patch.dict(os.environ, {"CURSEFORGE_ID": "123", "MODRINTH_ID": "project",
                                         "MODRINTH_TOKEN": "token", "MINECRAFT": MC,
                                         "VERSION": VERSION, "GITHUB_OUTPUT": str(output)}, clear=True):
                published.main()
            self.assertEqual(plan.call_args.args, ("123", "project", "token", MC, VERSION,
                                                   "dimensionalfluxminer"))
            self.assertEqual(output.read_text(), "curseforge=false\nmodrinth=true\n")


if __name__ == "__main__":
    unittest.main()
