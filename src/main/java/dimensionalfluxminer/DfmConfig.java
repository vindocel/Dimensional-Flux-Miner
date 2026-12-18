package dimensionalfluxminer;

import dimensionalfluxminer.machine.math.LevelTable;
import java.util.List;
import java.util.Map;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server configuration. By default each machine has a single energy source of truth, a fixed FE cost per operation: the
 * FE/t of every Rate level is that cost multiplied by the operations the level performs per tick, and the speed of the
 * levels is a geometric curve between two ends. Modpacks may replace either with an optional table of all ten levels
 * (speed per level, FE/t per level, or both); the cost of a level is then its FE/t divided by its operations per tick.
 */
public final class DfmConfig {
    /** Upper bound of every per-operation cost; keeps every FE/t, buffer and acceleration headroom well inside a long. */
    public static final long MAX_ENERGY_PER_OPERATION = 1_000_000_000L;
    /** Range of each entry of a speed table: operations per tick (64 is every machine's per-tick ceiling). */
    public static final double MIN_LEVEL_SPEED = 0.0001;
    public static final double MAX_LEVEL_SPEED = 64.0;
    /** Upper bound of each entry of a power table: 64 operations per tick at the highest cost per operation. */
    public static final long MAX_LEVEL_POWER = 64L * MAX_ENERGY_PER_OPERATION;
    /** Number of entries a level table must have. */
    public static final int LEVELS = 10;

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.LongValue MINER_ENERGY_PER_ATTEMPT = BUILDER
            .comment("Dimensional Flux Miner: FE spent by every mining attempt, at every Flux Rate (FE/t = attempts per tick x this).",
                    "Attempts rejected by the filter or lost to a full output also cost it. Replaces the old minimumFEPerTick/maximumFEPerTick.")
            .defineInRange("miner.energyPerAttempt", 24_000L, 1L, MAX_ENERGY_PER_OPERATION);
    public static final ModConfigSpec.DoubleValue MINER_MIN_RATE = BUILDER
            .comment("Dimensional Flux Miner: mining attempts per logical tick at Flux Rate 1 (minimumProductionRate).")
            .defineInRange("miner.minimumProductionRate", 0.0125, 0.0001, 64.0);
    public static final ModConfigSpec.DoubleValue MINER_MAX_RATE = BUILDER
            .comment("Dimensional Flux Miner: mining attempts per normal logical cycle at Flux Rate 10 (maximumProductionRate). Can be lowered, never raised above 64.")
            .defineInRange("miner.maximumProductionRate", 64.0, 0.0001, 64.0);

    public static final ModConfigSpec.LongValue CRUSHER_ENERGY_PER_OPERATION = BUILDER
            .comment("Mechanical Crusher: FE spent by every input item crushed, at every Rate (the Efficiency Upgrade halves it).",
                    "Rate 1 = 1 operation / 200 ticks, Rate 10 = 64 operations per tick. Replaces the old minimumFEPerTick/maximumFEPerTick.")
            .defineInRange("crusher.energyPerOperation", 2_400L, 1L, MAX_ENERGY_PER_OPERATION);

    public static final ModConfigSpec.LongValue ELECTRIC_FURNACE_ALLOY_ENERGY = BUILDER
            .comment("Electric Furnace: FE spent by one standard alloy execution (one unit of each ingredient), at every Rate.",
                    "A recipe asking for N units of an ingredient counts as N units of work. The Efficiency Upgrade halves it.")
            .defineInRange("electric_furnace.alloyEnergyPerOperation", 3_000L, 1L, MAX_ENERGY_PER_OPERATION);
    public static final ModConfigSpec.LongValue ELECTRIC_FURNACE_FURNACE_ENERGY = BUILDER
            .comment("Electric Furnace: FE spent by three items smelted in the furnace lanes (one item costs a third of it), at every Rate.",
                    "The Efficiency Upgrade halves it. Replaces the old electric_furnace.minimumFEPerTick/maximumFEPerTick.")
            .defineInRange("electric_furnace.furnaceEnergyPerThreeItems", 6_000L, 1L, MAX_ENERGY_PER_OPERATION);

    // Optional tables of the ten speed levels. Empty (the default) keeps the curves above; a table must list all ten
    // levels, otherwise it is ignored with a warning. A speed table replaces the geometric speed curve, a power table
    // replaces the fixed cost per operation (the cost of a level is then its FE/t divided by its operations per tick).
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> MINER_SPEED_BY_LEVEL = BUILDER
            .comment("Optional: mining attempts per logical tick of each Flux Rate, all ten levels (e.g. [0.0125, 0.03, ..., 64]).",
                    "Empty = the curve of minimumProductionRate / maximumProductionRate. Each value from 0.0001 to 64.")
            .defineListAllowEmpty("miner.speedByLevel", List.of(), () -> 1.0, o -> inRange(o, MIN_LEVEL_SPEED, MAX_LEVEL_SPEED));
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> MINER_POWER_BY_LEVEL = BUILDER
            .comment("Optional: FE/t of each Flux Rate at full speed, all ten levels. Empty = attempts per tick x energyPerAttempt.",
                    "The FE of one attempt at a level is its FE/t divided by its attempts per tick. Each value from 1 to " + MAX_LEVEL_POWER + ".")
            .defineListAllowEmpty("miner.powerByLevel", List.of(), () -> 1L, o -> inRange(o, 1, MAX_LEVEL_POWER));
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> CRUSHER_SPEED_BY_LEVEL = BUILDER
            .comment("Optional: operations (input items) per tick of each Rate, all ten levels.",
                    "Empty = 1 operation / 200 ticks at Rate 1 up to 64 per tick at Rate 10. Each value from 0.0001 to 64.")
            .defineListAllowEmpty("crusher.speedByLevel", List.of(), () -> 1.0, o -> inRange(o, MIN_LEVEL_SPEED, MAX_LEVEL_SPEED));
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> CRUSHER_POWER_BY_LEVEL = BUILDER
            .comment("Optional: FE/t of each Rate at full speed without the Efficiency Upgrade (which halves it), all ten levels.",
                    "Empty = operations per tick x energyPerOperation. Each value from 1 to " + MAX_LEVEL_POWER + ".")
            .defineListAllowEmpty("crusher.powerByLevel", List.of(), () -> 1L, o -> inRange(o, 1, MAX_LEVEL_POWER));
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> ELECTRIC_FURNACE_SPEED_BY_LEVEL = BUILDER
            .comment("Optional: operations per lane per tick of each Rate for a standard 10 s (200 tick) recipe, all ten levels.",
                    "Other durations keep the proportion of the default curve. Empty = 1/200 at Rate 1 up to 64 at Rate 10. Each value from 0.0001 to 64.")
            .defineListAllowEmpty("electric_furnace.speedByLevel", List.of(), () -> 1.0, o -> inRange(o, MIN_LEVEL_SPEED, MAX_LEVEL_SPEED));
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> ELECTRIC_FURNACE_FURNACE_POWER_BY_LEVEL = BUILDER
            .comment("Optional: FE/t of each Rate with the three lanes smelting standard recipes, without the upgrade, all ten levels.",
                    "Empty = items per tick x furnaceEnergyPerThreeItems / 3. Each value from 1 to " + MAX_LEVEL_POWER + ".")
            .defineListAllowEmpty("electric_furnace.furnacePowerByLevel", List.of(), () -> 1L, o -> inRange(o, 1, MAX_LEVEL_POWER));
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> ELECTRIC_FURNACE_ALLOY_POWER_BY_LEVEL = BUILDER
            .comment("Optional: FE/t of each Rate running a standard alloy (one unit of each ingredient, 200 ticks), without the upgrade, all ten levels.",
                    "Empty = executions per tick x alloyEnergyPerOperation. Each value from 1 to " + MAX_LEVEL_POWER + ".")
            .defineListAllowEmpty("electric_furnace.alloyPowerByLevel", List.of(), () -> 1L, o -> inRange(o, 1, MAX_LEVEL_POWER));

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ELECTRIC_FURNACE_EXTERNAL_ALLOY_TYPES = BUILDER
            .comment("Electric Furnace: recipe types of other mods also run as alloys when their recipes have 1 to 3 counted item",
                    "ingredients and item results (a second result becomes the byproduct). Types of mods that are not installed are ignored.")
            .defineListAllowEmpty("electric_furnace.externalAlloyRecipeTypes", List.of("enderio:alloy_smelting", "oritech:foundry"),
                    //? if >=26.1 {
                    () -> "", o -> o instanceof String s && Identifier.tryParse(s) != null);
                    //?} else {
                    /*() -> "", o -> o instanceof String s && ResourceLocation.tryParse(s) != null);
                    *///?}

    public static final ModConfigSpec.BooleanValue ORE_GENERATION = BUILDER
            .comment("Dimensional Flux Shard ores: generate them in new Overworld chunks. Turning it off does not remove ores",
                    "already generated. The ores are shared with Steelframe Lib: they still generate while another installed",
                    "mod (such as Dimensional Flux) asks for them, unless Steelframe's own server config sets them to NEVER.")
            .define("worldgen.enableOreGeneration", true);

    public static final ModConfigSpec.BooleanValue CORRUPTION_ENABLED = BUILDER
            .comment("Dimensional Death: whether the Basic Core may corrupt terrain at all. When false the Basic Core finds",
                    "no matter to drain (it never gets DM without corrupting); the Stabilized Core is not affected.")
            .define("corruption.enabled", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CORRUPTION_BLOCKED_DIMENSIONS = BUILDER
            .comment("Dimensional Death: dimensions where nothing is ever corrupted (and Corrupted Water does not spread).")
            //? if >=26.1 {
            .defineListAllowEmpty("corruption.blockedDimensions", List.of(), () -> "", o -> o instanceof String s && Identifier.tryParse(s) != null);
            //?} else {
            /*.defineListAllowEmpty("corruption.blockedDimensions", List.of(), () -> "", o -> o instanceof String s && ResourceLocation.tryParse(s) != null);
            *///?}
    public static final ModConfigSpec.BooleanValue CORRUPTION_SPAWN_PROTECTION = BUILDER
            .comment("Dimensional Death: never corrupt inside the server's spawn protection (spawn-protection of server.properties,",
                    "a square around the world spawn in the Overworld).")
            .define("corruption.respectSpawnProtection", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CORRUPTION_PROTECTED_REGIONS = BUILDER
            .comment("Dimensional Death: administrative regions that are never corrupted, one per entry as",
                    "\"<dimension>,<x1>,<z1>,<x2>,<z2>\" (block coordinates, both corners included), e.g. \"minecraft:overworld,-100,-100,100,100\".")
            .defineListAllowEmpty("corruption.protectedRegions", List.of(), () -> "", o -> o instanceof String s && Region.parse(s) != null);
    public static final ModConfigSpec.ConfigValue<String> CLAIM_FAILURE_POLICY = BUILDER
            .comment("Dimensional Death: what to do when an installed claim system (FTB Chunks, Open Parties and Claims) cannot be",
                    "queried. \"deny\": no corruption anywhere until it works again (safe default). \"ignore\": treat it as not installed.")
            .define("corruption.claimFailurePolicy", "deny", o -> "deny".equals(o) || "ignore".equals(o));

    public static final ModConfigSpec.ConfigValue<String> TANK_PERSONAL_ITEM = BUILDER
            .comment("Dimensional Tanks: item that turns a tank's code into a personal one (a channel of its own for the player",
                    "who used it). Using the tank empty-handed while sneaking makes it public again and gives the item back.")
            //? if >=26.1 {
            .define("tank.personalItem", "minecraft:diamond", o -> o instanceof String s && Identifier.tryParse(s) != null);
            //?} else {
            /*.define("tank.personalItem", "minecraft:diamond", o -> o instanceof String s && ResourceLocation.tryParse(s) != null);
            *///?}
    public static final ModConfigSpec.BooleanValue TANK_ANARCHY_MODE = BUILDER
            .comment("Dimensional Tanks: a broken personal tank drops as a public one, plus the personal item.")
            .define("tank.anarchyMode", false);
    public static final ModConfigSpec.IntValue TANK_CONTAINER_TICKS = BUILDER
            .comment("Single Dimensional Tank: game ticks per container conversion in each local slot. Each slot runs independently.")
            .defineInRange("tank.containerTicks", 5, 1, 1200);

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** An administrative rectangle of one dimension (block coordinates, inclusive). */
    //? if >=26.1 {
    public record Region(Identifier dimension, int minX, int minZ, int maxX, int maxZ) {
    //?} else {
    /*public record Region(ResourceLocation dimension, int minX, int minZ, int maxX, int maxZ) {
    *///?}
        public static Region parse(String text) {
            String[] parts = text.split(",");
            if (parts.length != 5) {
                return null;
            }
            //? if >=26.1 {
            Identifier dimension = Identifier.tryParse(parts[0].trim());
            //?} else {
            /*ResourceLocation dimension = ResourceLocation.tryParse(parts[0].trim());
            *///?}
            if (dimension == null) {
                return null;
            }
            try {
                int x1 = Integer.parseInt(parts[1].trim());
                int z1 = Integer.parseInt(parts[2].trim());
                int x2 = Integer.parseInt(parts[3].trim());
                int z2 = Integer.parseInt(parts[4].trim());
                return new Region(dimension, Math.min(x1, x2), Math.min(z1, z2), Math.max(x1, x2), Math.max(z1, z2));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        //? if >=26.1 {
        public boolean contains(Identifier dim, int x, int z) {
        //?} else {
        /*public boolean contains(ResourceLocation dim, int x, int z) {
        *///?}
            return dimension.equals(dim) && x >= minX && x <= maxX && z >= minZ && z <= maxZ;
        }
    }

    /**
     * Values set by server scripts, by key ("miner.energyPerAttempt"). They take precedence over the file while the
     * scripts that set them are loaded, are never written to the file, and are sent to the clients (guide numbers).
     */
    private static volatile Map<String, Object> overrides = Map.of();
    private static volatile Map<String, Object> remoteValues = Map.of();
    private static volatile java.util.Set<String> remoteScripted = java.util.Set.of();
    private static volatile Map<String, ModConfigSpec.ConfigValue<?>> keys;

    /** Every option of the file, by key. */
    public static Map<String, ModConfigSpec.ConfigValue<?>> keys() {
        Map<String, ModConfigSpec.ConfigValue<?>> map = keys;
        if (map == null) {
            Map<String, ModConfigSpec.ConfigValue<?>> found = new java.util.TreeMap<>();
            collect(SPEC.getValues().valueMap().values(), found);
            keys = map = java.util.Collections.unmodifiableMap(found);
        }
        return map;
    }

    private static void collect(Iterable<Object> values, Map<String, ModConfigSpec.ConfigValue<?>> found) {
        for (Object value : values) {
            if (value instanceof ModConfigSpec.ConfigValue<?> config) {
                found.put(String.join(".", config.getPath()), config);
            } else if (value instanceof com.electronwill.nightconfig.core.UnmodifiableConfig inner) {
                collect(inner.valueMap().values(), found);
            }
        }
    }

    /**
     * Converts a script or network value to the type of the option and checks it against the same limits as the file.
     *
     * @throws IllegalArgumentException for an unknown key or a value the file would not accept
     */
    public static Object checkedOverride(String key, Object raw) {
        ModConfigSpec.ConfigValue<?> config = keys().get(key);
        if (config == null) {
            throw new IllegalArgumentException("Unknown option '" + key + "'. Options: " + String.join(", ", keys().keySet()));
        }
        Object converted = convert(config.getDefault(), raw);
        if (converted == null || !config.getSpec().test(converted)) {
            var range = config.getSpec().getRange();
            throw new IllegalArgumentException("Invalid value " + raw + " for '" + key + "'"
                    + (range != null ? " (allowed: " + range + ")" : ""));
        }
        return converted;
    }

    private static Object convert(Object def, Object raw) {
        if (raw == null) {
            return null;
        }
        if (def instanceof Long || def instanceof Integer) {
            if (!(raw instanceof Number)) return null;
            try {
                java.math.BigDecimal number = new java.math.BigDecimal(raw.toString());
                return def instanceof Long ? (Object) number.longValueExact() : (Object) number.intValueExact();
            } catch (ArithmeticException | NumberFormatException invalid) {
                return null;
            }
        }
        if (def instanceof Double) {
            return raw instanceof Number n ? (Object) n.doubleValue() : null;
        }
        if (def instanceof Boolean) {
            return raw instanceof Boolean b ? b : null;
        }
        if (def instanceof String) {
            return raw instanceof CharSequence s ? s.toString() : null;
        }
        if (def instanceof List<?> && raw instanceof Iterable<?> items) {
            List<Object> list = new java.util.ArrayList<>();
            for (Object item : items) {
                if (item instanceof Number n) {
                    double d = n.doubleValue();
                    list.add(Double.isFinite(d) && d == Math.rint(d) && Math.abs(d) < 9.0E15 ? (Object) n.longValue() : (Object) d);
                } else if (item instanceof CharSequence s) {
                    list.add(s.toString());
                } else {
                    return null;
                }
            }
            return List.copyOf(list);
        }
        return null;
    }

    /** Replaces every script value at once ({@link #checkedOverride} values) and drops what was parsed from the old ones. */
    public static void setOverrides(Map<String, Object> values) {
        overrides = Map.copyOf(values);
        invalidateCaches();
    }

    public static Map<String, Object> overrides() {
        return overrides;
    }

    public static Map<String, Object> fileValues() {
        Map<String, Object> values = new java.util.LinkedHashMap<>();
        keys().forEach((key, option) -> values.put(key, SPEC.isLoaded() ? option.get() : option.getDefault()));
        return Map.copyOf(values);
    }

    public static Map<String, Object> effectiveValues() {
        Map<String, Object> values = new java.util.LinkedHashMap<>(fileValues());
        values.putAll(remoteValues);
        values.putAll(overrides);
        return Map.copyOf(values);
    }

    public static java.util.Set<String> scriptedKeys() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() != null
                ? overrides.keySet() : remoteScripted;
    }

    /** A remote snapshot is separate from the integrated server's sparse script overrides. */
    public static void acceptRemoteValues(Map<String, Object> values, java.util.Set<String> scripted) {
        if (!values.keySet().equals(keys().keySet()) || !values.keySet().containsAll(scripted)) {
            throw new IllegalArgumentException("Incomplete configuration snapshot");
        }
        if (net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() == null) {
            remoteValues = Map.copyOf(values);
            remoteScripted = java.util.Set.copyOf(scripted);
            invalidateCaches();
        }
    }

    public static void clearRemoteValues() {
        remoteValues = Map.of();
        remoteScripted = java.util.Set.of();
        invalidateCaches();
    }

    /** Typed editor validation; decimal strings preserve exact long values. */
    public static Object checkedValue(String key, Object raw) {
        var option = keys().get(key);
        if (option == null) throw new IllegalArgumentException("Unknown option: " + key);
        Object fallback = option.getDefault();
        try {
            if (fallback instanceof Number) {
                java.math.BigDecimal number = new java.math.BigDecimal(raw.toString().trim());
                raw = fallback instanceof Long ? (Object) number.longValueExact()
                        : fallback instanceof Integer ? (Object) number.intValueExact() : (Object) number.doubleValue();
            } else if (fallback instanceof List<?> && raw instanceof Iterable<?> items) {
                List<Object> list = new java.util.ArrayList<>();
                for (Object item : items) {
                    String text = item.toString().trim();
                    if (text.isEmpty()) continue;
                    if (text.length() > 256 || list.size() >= 1024) throw new IllegalArgumentException("List too large");
                    if (key.endsWith("ByLevel")) {
                        java.math.BigDecimal number = new java.math.BigDecimal(text);
                        list.add(key.endsWith("speedByLevel") ? (Object) number.doubleValue() : (Object) number.longValueExact());
                    } else list.add(text);
                }
                if (key.endsWith("ByLevel") && !list.isEmpty() && list.size() != LEVELS)
                    throw new IllegalArgumentException("A level table needs exactly ten values");
                raw = List.copyOf(list);
            }
            return checkedOverride(key, raw);
        } catch (ArithmeticException | NumberFormatException invalid) {
            throw new IllegalArgumentException("Invalid number for " + key, invalid);
        }
    }

    /** Validates everything before applying, saves on the server thread and retains script ownership. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void saveValues(Map<String, ?> changes) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread() || !SPEC.isLoaded())
            throw new IllegalStateException("Server configuration is not editable here");
        if (changes.keySet().stream().anyMatch(overrides::containsKey))
            throw new IllegalStateException("A script controls one of the changed options");
        Map<String, Object> checked = new java.util.LinkedHashMap<>();
        changes.forEach((key, raw) -> checked.put(key, checkedValue(key, raw)));
        if (checked.isEmpty()) return;
        var before = fileValues();
        try {
            checked.forEach((key, value) -> ((ModConfigSpec.ConfigValue) keys().get(key)).set(value));
            keys().get(checked.keySet().iterator().next()).save();
        } catch (RuntimeException failure) {
            before.forEach((key, value) -> ((ModConfigSpec.ConfigValue) keys().get(key)).set(value));
            invalidateCaches();
            throw failure;
        }
        invalidateCaches();
        dimensionalfluxminer.network.ConfigOverridesPayload.sendToAll();
    }

    @SuppressWarnings("unchecked")
    private static <T> T value(ModConfigSpec.ConfigValue<T> config) {
        Map<String, Object> current = overrides;
        Object remote = remoteValues.get(String.join(".", config.getPath()));
        if (!current.isEmpty()) {
            Object override = current.get(String.join(".", config.getPath()));
            if (override != null) {
                return (T) override;
            }
        }
        return remote != null ? (T) remote : SPEC.isLoaded() ? config.get() : config.getDefault();
    }

    /** The corruption rules of the configuration, parsed once (they are read for every corrupted block and water flow). */
    //? if >=26.1 {
    public record CorruptionRules(boolean enabled, java.util.Set<Identifier> blockedDimensions, boolean spawnProtection,
    //?} else {
    /*public record CorruptionRules(boolean enabled, java.util.Set<ResourceLocation> blockedDimensions, boolean spawnProtection,
    *///?}
                                  List<Region> regions, boolean claimFailureDenies) {
    }

    private static volatile CorruptionRules corruptionRules;

    public static CorruptionRules corruptionRules() {
        CorruptionRules rules = corruptionRules;
        if (rules == null) {
            rules = new CorruptionRules(value(CORRUPTION_ENABLED),
                    //? if >=26.1 {
                    java.util.Set.copyOf(value(CORRUPTION_BLOCKED_DIMENSIONS).stream().map(Identifier::tryParse)
                    //?} else {
                    /*java.util.Set.copyOf(value(CORRUPTION_BLOCKED_DIMENSIONS).stream().map(ResourceLocation::tryParse)
                    *///?}
                            .filter(java.util.Objects::nonNull).toList()),
                    value(CORRUPTION_SPAWN_PROTECTION),
                    value(CORRUPTION_PROTECTED_REGIONS).stream().map(Region::parse).filter(java.util.Objects::nonNull).toList(),
                    !"ignore".equals(value(CLAIM_FAILURE_POLICY)));
            if (SPEC.isLoaded() || !overrides.isEmpty()) {
                corruptionRules = rules;
            }
        }
        return rules;
    }

    /** Drops the parsed rules and level tables whenever the server configuration is loaded or edited. */
    public static void onConfigChanged(net.neoforged.fml.event.config.ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            invalidateCaches();
            if (!(event instanceof net.neoforged.fml.event.config.ModConfigEvent.Unloading)) {
                dimensionalfluxminer.network.ConfigOverridesPayload.sendToAll();
            }
        }
    }

    /** Drops every value parsed from the configuration (also used by tests that change it in memory). */
    public static void invalidateCaches() {
        corruptionRules = null;
        LEVEL_TABLES.clear();
    }

    private static boolean inRange(Object o, double min, double max) {
        return o instanceof Number n && n.doubleValue() >= min && n.doubleValue() <= max && Double.isFinite(n.doubleValue());
    }

    private static final java.util.Map<ModConfigSpec.ConfigValue<List<? extends Number>>, java.util.Optional<LevelTable>> LEVEL_TABLES =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * The configured table of the ten levels, or null when it is not set (the machine then uses its default curve). A
     * table that does not list exactly ten levels is ignored, with a warning, so a partial table never mixes with the
     * default curve. Parsed once per configuration load.
     */
    public static LevelTable levelTable(ModConfigSpec.ConfigValue<List<? extends Number>> config) {
        if (!SPEC.isLoaded() && !overrides.containsKey(String.join(".", config.getPath()))
                && !remoteValues.containsKey(String.join(".", config.getPath()))) {
            return null;
        }
        return LEVEL_TABLES.computeIfAbsent(config, c -> {
            List<? extends Number> values = value(c);
            if (values.isEmpty()) {
                return java.util.Optional.empty();
            }
            if (values.size() != LEVELS) {
                DimensionalFluxMiner.LOGGER.warn("Config {} lists {} levels instead of {}; it is ignored and the default curve is used",
                        String.join(".", c.getPath()), values.size(), LEVELS);
                return java.util.Optional.empty();
            }
            double[] table = new double[LEVELS];
            for (int i = 0; i < LEVELS; i++) {
                table[i] = values.get(i).doubleValue();
            }
            return java.util.Optional.of(new LevelTable(table));
        }).orElse(null);
    }

    public static boolean corruptionEnabled() {
        return corruptionRules().enabled();
    }

    //? if >=26.1 {
    public static java.util.Set<Identifier> corruptionBlockedDimensions() {
    //?} else {
    /*public static java.util.Set<ResourceLocation> corruptionBlockedDimensions() {
    *///?}
        return corruptionRules().blockedDimensions();
    }

    public static boolean corruptionRespectsSpawnProtection() {
        return corruptionRules().spawnProtection();
    }

    public static List<Region> corruptionProtectedRegions() {
        return corruptionRules().regions();
    }

    public static boolean claimFailureDenies() {
        return corruptionRules().claimFailureDenies();
    }

    private DfmConfig() {
    }

    /** Recipe types of other mods run as alloys by the Electric Furnace. */
    /** Item that makes a Dimensional Tank personal (diamond unless configured; an unknown id falls back to it). */
    public static net.minecraft.world.item.Item tankPersonalItem() {
        //? if >=26.1 {
        Identifier id = Identifier.tryParse(value(TANK_PERSONAL_ITEM));
        //?} else {
        /*ResourceLocation id = ResourceLocation.tryParse(value(TANK_PERSONAL_ITEM));
        *///?}
        var item = id == null ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        return item == null || item == net.minecraft.world.item.Items.AIR ? net.minecraft.world.item.Items.DIAMOND : item;
    }

    /** Whether this mod asks Steelframe for the shard ores now (read each time a vein is about to be placed). */
    public static boolean oreGeneration() {
        return value(ORE_GENERATION);
    }

    public static boolean tankAnarchyMode() {
        return value(TANK_ANARCHY_MODE);
    }

    public static int tankContainerTicks() {
        return value(TANK_CONTAINER_TICKS);
    }

    //? if >=26.1 {
    public static List<Identifier> externalAlloyTypes() {
    //?} else {
    /*public static List<ResourceLocation> externalAlloyTypes() {
    *///?}
        List<? extends String> ids = value(ELECTRIC_FURNACE_EXTERNAL_ALLOY_TYPES);
        //? if >=26.1 {
        return ids.stream().map(Identifier::tryParse).filter(java.util.Objects::nonNull).toList();
        //?} else {
        /*return ids.stream().map(ResourceLocation::tryParse).filter(java.util.Objects::nonNull).toList();
        *///?}
    }

    /** FE cost of one operation; the default while the server configuration is not loaded. */
    public static long energy(ModConfigSpec.LongValue cost) {
        long value = value(cost);
        return Math.max(1L, Math.min(MAX_ENERGY_PER_OPERATION, value));
    }

    /** Returns a valid {min, max} pair; an invalid configuration falls back to the defaults. */
    public static double[] range(ModConfigSpec.DoubleValue min, ModConfigSpec.DoubleValue max) {
        double lo = value(min);
        double hi = value(max);
        if (!(lo > 0) || !(hi > lo)) {
            return new double[] {min.getDefault(), max.getDefault()};
        }
        return new double[] {lo, hi};
    }
}
