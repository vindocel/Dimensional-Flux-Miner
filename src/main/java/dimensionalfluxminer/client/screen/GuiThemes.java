package dimensionalfluxminer.client.screen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dimensionalfluxminer.DimensionalFluxMiner;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.fml.loading.FMLPaths;
import steelframe.api.theme.Theme;

/**
 * The player's own settings of the machines, kept on this computer (never sent to the server, so every player has them
 * their way): {@code config/dimensionalfluxminer-themes.json}. The look of the screens, screen color (light / dark) and
 * theme color ({@link IconColor}: blue by default, purple or a custom color; it also colors the animated terminal of
 * the machines in the world, see {@code TerminalTint}). Saved white choices from before 2026-11-23 load as blue:
 * <ul>
 *     <li>{@code applyToAll} (shared by every machine): every screen uses {@code allDark} and {@code allIcons};</li>
 *     <li>otherwise each machine uses its own choices, and a machine never chosen uses the shared ones, so turning
 *     {@code applyToAll} off changes nothing on screen until a machine gets its own choice.</li>
 * </ul>
 * The sound volume of each machine ({@code volumes}, 0 to 100 %, 100 when never set) is always its own.
 * Machines are told apart by world (folder of the save, or the server address), dimension and position.
 */
public final class GuiThemes {
    static final int DEFAULT_CUSTOM_COLOR = 0xEF8B32;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE = "dimensionalfluxminer-themes.json";

    private static boolean loaded;
    private static boolean applyToAll = true;
    private static boolean allDark;
    private static IconColor allIcons = IconColor.BLUE;
    private static int allCustomColor = DEFAULT_CUSTOM_COLOR;
    private static final Map<String, Boolean> MACHINES = new LinkedHashMap<>();
    private static final Map<String, IconColor> ACCENTS = new LinkedHashMap<>();
    private static final Map<String, Integer> CUSTOM_COLORS = new LinkedHashMap<>();
    private static final Map<String, Integer> VOLUMES = new LinkedHashMap<>();

    private GuiThemes() {
    }

    /** Sound volume of the machine at {@code pos} in the player's current world, 0 to 100 (%). */
    public static synchronized int volume(BlockPos pos) {
        load();
        return VOLUMES.getOrDefault(key(pos), 100);
    }

    static synchronized void setVolume(BlockPos pos, int percent) {
        load();
        int value = Math.max(0, Math.min(100, percent));
        if (value == 100) {
            VOLUMES.remove(key(pos));
        } else {
            VOLUMES.put(key(pos), value);
        }
        save();
    }

    static synchronized boolean applyToAll() {
        load();
        return applyToAll;
    }

    /** Look of the machine at {@code pos} in the player's current world and dimension. */
    static synchronized boolean dark(BlockPos pos) {
        load();
        if (applyToAll) {
            return allDark;
        }
        return MACHINES.getOrDefault(key(pos), allDark);
    }

    /** Steelframe theme of the machine at {@code pos} in the player's current world and dimension. */
    static synchronized Theme theme(BlockPos pos) {
        return (dark(pos) ? Theme.DARK : Theme.LIGHT).withAccent(icons(pos).accent(customRgb(pos)));
    }

    /** Chooses the look for this machine, or for every machine while {@link #applyToAll} is on. */
    static synchronized void choose(BlockPos pos, boolean dark) {
        load();
        if (applyToAll) {
            allDark = dark;
        } else {
            MACHINES.put(key(pos), dark);
        }
        save();
    }

    /** Theme color of the machine at {@code pos} (blue by default). */
    public static synchronized IconColor icons(BlockPos pos) {
        load();
        if (applyToAll) {
            return allIcons;
        }
        return ACCENTS.getOrDefault(key(pos), allIcons);
    }

    /** Chooses the theme color for this machine, or for every machine while {@link #applyToAll} is on. */
    static synchronized void chooseAccent(BlockPos pos, IconColor color) {
        load();
        if (applyToAll) {
            allIcons = color;
        } else {
            ACCENTS.put(key(pos), color);
        }
        save();
        refreshTerminals(pos);
    }

    /** Color (0xRRGGBB) of the animated terminal of the machine at {@code pos}; read while chunks are built. */
    public static synchronized int terminalRgb(BlockPos pos) {
        return icons(pos).terminalRgb(customRgb(pos));
    }

    /** Shared theme color (0xRRGGBB): items and guide pictures. */
    public static synchronized int globalTerminalRgb() {
        load();
        return allIcons.terminalRgb(allCustomColor);
    }

    /** Redraws the terminals that show the color just chosen: this machine, or every machine while shared. */
    private static void refreshTerminals(BlockPos pos) {
        if (applyToAll) {
            dimensionalfluxminer.client.render.TerminalTint.refreshAll();
        } else {
            dimensionalfluxminer.client.render.TerminalTint.refresh(pos);
        }
    }

    /** Vertex color of the energy fill of the machine at {@code pos} (its custom color, otherwise white). */
    public static synchronized int energyTint(BlockPos pos) {
        return icons(pos).energyTint(customRgb(pos));
    }

    static synchronized int customRgb(BlockPos pos) {
        load();
        return applyToAll ? allCustomColor : CUSTOM_COLORS.getOrDefault(key(pos), allCustomColor);
    }

    static synchronized void chooseCustom(BlockPos pos, int rgb) {
        load();
        if (applyToAll) {
            allCustomColor = rgb & 0xFFFFFF;
            allIcons = IconColor.CUSTOM;
        } else {
            CUSTOM_COLORS.put(key(pos), rgb & 0xFFFFFF);
            ACCENTS.put(key(pos), IconColor.CUSTOM);
        }
        save();
        refreshTerminals(pos);
    }

    /**
     * Turns "apply to all" on or off from the machine at {@code pos}. On: that machine's screen and icon colors become
     * those of every machine. Off: that machine keeps the colors it shows (no machine goes back to the defaults). The
     * volume is never shared.
     */
    static synchronized void setApplyToAll(BlockPos pos, boolean value) {
        load();
        boolean currentDark = dark(pos);
        IconColor currentIcons = icons(pos);
        int currentRgb = customRgb(pos);
        applyToAll = value;
        if (value) {
            allDark = currentDark;
            allIcons = currentIcons;
            allCustomColor = currentRgb;
        } else {
            MACHINES.put(key(pos), currentDark);
            ACCENTS.put(key(pos), currentIcons);
            CUSTOM_COLORS.put(key(pos), currentRgb);
        }
        save();
        dimensionalfluxminer.client.render.TerminalTint.refreshAll();
    }

    /** Global preferences without a synthetic device position or changes to per-device maps. */
    public static synchronized Map<String, Object> globalPreferences() {
        load();
        return Map.of("appearance.dark", allDark, "appearance.shared", applyToAll,
                "appearance.icons", allIcons.id(), "appearance.color", String.format(java.util.Locale.ROOT, "%06X", allCustomColor));
    }

    public static synchronized void setGlobalPreferences(Map<String, Object> values) {
        load();
        boolean oldDark = allDark, oldShared = applyToAll;
        IconColor oldIcons = allIcons;
        int oldColor = allCustomColor;
        try {
            allDark = (boolean) values.get("appearance.dark");
            applyToAll = (boolean) values.get("appearance.shared");
            allIcons = IconColor.valueOf(((String) values.get("appearance.icons")).toUpperCase(java.util.Locale.ROOT));
            allCustomColor = Integer.parseInt((String) values.get("appearance.color"), 16);
            writePreferences();
            dimensionalfluxminer.client.render.TerminalTint.refreshAll();
        } catch (RuntimeException failure) {
            allDark = oldDark; applyToAll = oldShared; allIcons = oldIcons; allCustomColor = oldColor;
            throw failure;
        }
    }

    private static String key(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        String world;
        IntegratedServer server = mc.getSingleplayerServer();
        if (server != null) {
            Path root = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            world = "local:" + root.getFileName();
        } else if (mc.getCurrentServer() != null) {
            world = "server:" + mc.getCurrentServer().ip;
        } else {
            world = "unknown";
        }
        //? if >=26.1 {
        String dimension = mc.level != null ? mc.level.dimension().identifier().toString() : "unknown";
        //?} else {
        /*String dimension = mc.level != null ? mc.level.dimension().location().toString() : "unknown";
        *///?}
        return world + "|" + dimension + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    private static Path path() {
        return FMLPaths.CONFIGDIR.get().resolve(FILE);
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path path = path();
        if (!Files.exists(path)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json == null) {
                return;
            }
            applyToAll = !json.has("applyToAll") || json.get("applyToAll").getAsBoolean();
            allDark = json.has("allDark") && json.get("allDark").getAsBoolean();
            allCustomColor = json.has("allCustomColor") ? json.get("allCustomColor").getAsInt() & 0xFFFFFF : DEFAULT_CUSTOM_COLOR;
            if (json.has("allIcons")) {
                allIcons = IconColor.byId(json.get("allIcons").getAsString());
            } else if (json.has("allPurple") && json.get("allPurple").getAsBoolean()) {
                // Files from before the white icons kept only purple or not; not purple is the default (blue) now.
                allIcons = IconColor.PURPLE;
            }
            // Replace the former inactive cyan default without changing an active custom choice.
            if (allIcons != IconColor.CUSTOM && allCustomColor == 0x45E5E9) {
                allCustomColor = DEFAULT_CUSTOM_COLOR;
            }
            if (json.has("machines")) {
                json.getAsJsonObject("machines").entrySet().forEach(e -> MACHINES.put(e.getKey(), "dark".equals(e.getValue().getAsString())));
            }
            if (json.has("accents")) {
                json.getAsJsonObject("accents").entrySet().forEach(e -> ACCENTS.put(e.getKey(), IconColor.byId(e.getValue().getAsString())));
            }
            if (json.has("volumes")) {
                json.getAsJsonObject("volumes").entrySet().forEach(e -> VOLUMES.put(e.getKey(), Math.max(0, Math.min(100, e.getValue().getAsInt()))));
            }
            if (json.has("customColors")) {
                json.getAsJsonObject("customColors").entrySet().forEach(e -> CUSTOM_COLORS.put(e.getKey(), e.getValue().getAsInt() & 0xFFFFFF));
                CUSTOM_COLORS.replaceAll((key, rgb) -> ACCENTS.getOrDefault(key, allIcons) != IconColor.CUSTOM && rgb == 0x45E5E9
                        ? DEFAULT_CUSTOM_COLOR : rgb);
            }
        } catch (IOException | RuntimeException e) {
            DimensionalFluxMiner.LOGGER.warn("Could not read {}; the machine screens use the light look", path, e);
        }
    }

    private static void save() {
        try { writePreferences(); }
        catch (java.io.UncheckedIOException failure) {
            DimensionalFluxMiner.LOGGER.warn("Could not save {}", path(), failure);
        }
    }

    private static void writePreferences() {
        JsonObject json = new JsonObject();
        json.addProperty("applyToAll", applyToAll);
        json.addProperty("allDark", allDark);
        json.addProperty("allIcons", allIcons.id());
        json.addProperty("allCustomColor", allCustomColor);
        JsonObject machines = new JsonObject();
        MACHINES.forEach((key, dark) -> machines.addProperty(key, dark ? "dark" : "light"));
        json.add("machines", machines);
        JsonObject accents = new JsonObject();
        ACCENTS.forEach((key, color) -> accents.addProperty(key, color.id()));
        json.add("accents", accents);
        JsonObject customColors = new JsonObject();
        CUSTOM_COLORS.forEach(customColors::addProperty);
        json.add("customColors", customColors);
        JsonObject volumes = new JsonObject();
        VOLUMES.forEach(volumes::addProperty);
        json.add("volumes", volumes);
        Path path = path();
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            GSON.toJson(json, writer);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException("Could not save appearance preferences", e);
        }
    }
}
