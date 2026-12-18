package dimensionalfluxminer.gametest;

import dimensionalfluxminer.DimensionalFluxMiner;
import dimensionalfluxminer.registry.DfmBlocks;
import dimensionalfluxminer.registry.DfmItems;
import dimensionalfluxminer.registry.DfmRecipes;
import java.util.List;
import net.minecraft.core.BlockPos;
//? if <26.1 {
/*import net.minecraft.gametest.framework.GameTest;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
//? if >=26.1 {
import net.minecraft.world.level.block.FarmlandBlock;
//?} else {
/*import net.minecraft.world.level.block.FarmBlock;
*///?}
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
//? if >=26.1 {
import net.minecraft.world.item.crafting.RecipeMap;
//?} else {
/*import net.minecraft.world.item.crafting.RecipeManager;
*///?}
import net.minecraft.world.item.crafting.RecipeType;
//? if >=26.1 {

//?} else {
/*import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DimensionalFluxMiner.MOD_ID)
@PrefixGameTestTemplate(false)
*///?}
public final class ContentGameTests {
    private ContentGameTests() {
    }

    /** Every terrain conversion is data driven: each corruptible tag holds the vanilla blocks it replaces by default. */
    @GameTest(template = "empty_small")
    public static void corruptionConversionsAreTags(GameTestHelper helper) {
        helper.assertTrue(Blocks.DIRT.defaultBlockState().is(dimensionalfluxminer.registry.DfmTags.Blocks.CORRUPTIBLE_DIRT), "dirt");
        helper.assertTrue(Blocks.GRASS_BLOCK.defaultBlockState().is(dimensionalfluxminer.registry.DfmTags.Blocks.CORRUPTIBLE_GRASS), "grass block");
        helper.assertTrue(Blocks.POPPY.defaultBlockState().is(dimensionalfluxminer.registry.DfmTags.Blocks.CORRUPTIBLE_FLOWERS), "flowers");
        helper.assertFalse(Blocks.COARSE_DIRT.defaultBlockState().is(dimensionalfluxminer.registry.DfmTags.Blocks.CORRUPTIBLE_DIRT),
                "coarse dirt is not corrupted unless a datapack adds it");
        helper.assertTrue(Blocks.DIRT.defaultBlockState().is(dimensionalfluxminer.registry.DfmTags.Blocks.CORRUPTION_GROUND), "dirt is ground");
        helper.succeed();
    }

    /**
     * 16 crafting + 3 crushing + 10 ore_crushing + 2 alloying = 31 definitions, plus the compatibility recipes of the
     * mods present: Malum (5 ore_crushing), Forbidden Arcanus (2 ore_crushing) and Create (1 alloying).
     */
    @GameTest(template = "empty_small")
    public static void allRecipeDefinitionsLoad(GameTestHelper helper) {
        //? if >=26.1 {
        RecipeMap recipes = dimensionalfluxminer.recipe.Recipes.map(helper.getLevel());
        long crafting = recipes.byType(RecipeType.CRAFTING).stream()
        //?} else {
        /*RecipeManager recipes = helper.getLevel().getRecipeManager();
        long crafting = recipes.getAllRecipesFor(RecipeType.CRAFTING).stream()
        *///?}
                .map(RecipeHolder::id)
                //? if >=26.1 {
                .filter(id -> id.identifier().getNamespace().equals(DimensionalFluxMiner.MOD_ID))
                //?} else {
                /*.filter(id -> id.getNamespace().equals(DimensionalFluxMiner.MOD_ID))
                *///?}
                .count();
        //? if >=26.1 {
        int crushing = recipes.byType(DfmRecipes.CRUSHING.get()).size();
        int ore = recipes.byType(DfmRecipes.ORE_CRUSHING.get()).size();
        long alloying = recipes.byType(DfmRecipes.ALLOYING.get()).stream()
                .filter(h -> h.id().identifier().getNamespace().equals(DimensionalFluxMiner.MOD_ID))
        //?} else {
        /*int crushing = recipes.getAllRecipesFor(DfmRecipes.CRUSHING.get()).size();
        int ore = recipes.getAllRecipesFor(DfmRecipes.ORE_CRUSHING.get()).size();
        long alloying = recipes.getAllRecipesFor(DfmRecipes.ALLOYING.get()).stream()
                .filter(h -> h.id().getNamespace().equals(DimensionalFluxMiner.MOD_ID))
        *///?}
                .count();
        var mods = net.neoforged.fml.ModList.get();
        //? if >=26.1 {
        int expectedOre = 10 + (mods.isLoaded("malum") ? 5 : 0) + (mods.isLoaded("forbidden_arcanus") ? 2 : 0)
                + (mods.isLoaded("evilcraft") ? 1 : 0);
        //?} else {
        /*int expectedOre = 10 + (mods.isLoaded("malum") ? 5 : 0) + (mods.isLoaded("forbidden_arcanus") ? 2 : 0);
        *///?}
        // Steel, slag recovery and netherite, plus the Create andesite alloy.
        int expectedAlloying = 3 + (mods.isLoaded("create") ? 1 : 0);
        // 16 machine and material recipes plus the corrupted wood set (16 with the shelf on 26.x, 15 on 1.21.1).
        //? if >=26.1 {
        long expectedCrafting = 32;
        //?} else {
        /*long expectedCrafting = 31;
        *///?}
        helper.assertTrue(crafting == expectedCrafting, "crafting recipes: " + crafting + ", expected " + expectedCrafting);
        helper.assertTrue(crushing == 3, "crushing recipes: " + crushing);
        helper.assertTrue(ore == expectedOre, "ore_crushing recipes: " + ore + ", expected " + expectedOre);
        helper.assertTrue(alloying == expectedAlloying, "alloying recipes: " + alloying + ", expected " + expectedAlloying);
        helper.succeed();
    }

    /** Farmland next to Corrupted Water stays dry; the same layout with water gets wet (control). */
    @GameTest(template = "empty_large")
    public static void corruptedWaterNeverHydratesFarmland(GameTestHelper helper) {
        helper.assertTrue(farmlandMoisture(helper, DfmBlocks.CORRUPTED_WATER.get().defaultBlockState()) == 0,
                "farmland next to Corrupted Water got wet");
        helper.succeed();
    }

    @GameTest(template = "empty_large")
    public static void waterStillHydratesFarmland(GameTestHelper helper) {
        //? if >=26.1 {
        helper.assertTrue(farmlandMoisture(helper, Blocks.WATER.defaultBlockState()) == FarmlandBlock.MAX_MOISTURE,
        //?} else {
        /*helper.assertTrue(farmlandMoisture(helper, Blocks.WATER.defaultBlockState()) == FarmBlock.MAX_MOISTURE,
        *///?}
                "farmland next to water stayed dry");
        helper.succeed();
    }

    /** Dry farmland with a crop on it, a roof above (no rain) and the given liquid beside it, after random ticks. */
    private static int farmlandMoisture(GameTestHelper helper, BlockState liquid) {
        BlockPos farm = new BlockPos(2, 1, 2);
        helper.setBlock(farm, Blocks.FARMLAND.defaultBlockState());
        helper.setBlock(farm.above(), Blocks.WHEAT);
        helper.setBlock(farm.above(2), Blocks.STONE);
        helper.setBlock(farm.east(), liquid);
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(farm);
        for (int i = 0; i < 20; i++) {
            //? if >=26.1 {
            level.getBlockState(abs).randomTick(level, abs, level.getRandom());
            //?} else {
            /*level.getBlockState(abs).randomTick(level, abs, level.random);
            *///?}
        }
        BlockState state = level.getBlockState(abs);
        //? if >=26.1 {
        return state.is(Blocks.FARMLAND) ? state.getValue(FarmlandBlock.MOISTURE) : -1;
        //?} else {
        /*return state.is(Blocks.FARMLAND) ? state.getValue(FarmBlock.MOISTURE) : -1;
        *///?}
    }

    /** Sugar cane needs real water beside its ground; Corrupted Water does not count. */
    @GameTest(template = "empty_large")
    public static void sugarCaneCannotGrowBesideCorruptedWater(GameTestHelper helper) {
        BlockPos ground = new BlockPos(2, 1, 2);
        helper.setBlock(ground, Blocks.SAND);
        helper.setBlock(ground.east(), DfmBlocks.CORRUPTED_WATER.get());
        BlockPos cane = helper.absolutePos(ground.above());
        helper.assertFalse(Blocks.SUGAR_CANE.defaultBlockState().canSurvive(helper.getLevel(), cane),
                "sugar cane survives beside Corrupted Water");
        helper.setBlock(ground.east(), Blocks.WATER);
        helper.assertTrue(Blocks.SUGAR_CANE.defaultBlockState().canSurvive(helper.getLevel(), cane),
                "sugar cane does not survive beside water");
        helper.succeed();
    }

    //? if >=26.1 {
    /** Every item of the mod has its name in both language files (the tooltip shows the key otherwise). */
    @GameTest(template = "empty_small")
    public static void everyItemHasAName(GameTestHelper helper) {
        for (String lang : List.of("en_us", "pt_br")) {
            java.util.Set<String> keys;
            try (var in = DimensionalFluxMiner.class.getResourceAsStream("/assets/dimensionalfluxminer/lang/" + lang + ".json")) {
                helper.assertTrue(in != null, lang + ".json found");
                keys = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8))
                        .getAsJsonObject().keySet();
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
            for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                if (id.getNamespace().equals(DimensionalFluxMiner.MOD_ID)) {
                    String key = item.getDescriptionId();
                    helper.assertTrue(keys.contains(key), id + " has no name in " + lang + " (" + key + ")");
                }
            }
        }
        helper.succeed();
    }
    //?}
    /** Every advancement of the mod loads (its criteria, including the mod's own event trigger, parse). */
    @GameTest(template = "empty_small")
    public static void allAdvancementsLoad(GameTestHelper helper) {
        List<String> ids = List.of("root", "crusher", "electric_furnace", "steel", "slag_recovered", "reinforced_eye", "stronghold",
                "miner_formed", "first_ore", "ore_filtered", "max_speed", "thousand_per_second", "efficiency_upgrade",
                "matter_injected", "trash_to_treasure", "column_drained", "scorched_earth", "purple_dive", "warden_friend",
                "world_drained", "nautilus_shell");
        ServerAdvancementManager advancements = helper.getLevel().getServer().getAdvancements();
        for (String id : ids) {
            helper.assertTrue(advancements.get(DimensionalFluxMiner.id(id)) != null, "advancement missing: " + id);
        }
        long total = advancements.getAllAdvancements().stream()
                .filter(holder -> holder.id().getNamespace().equals(DimensionalFluxMiner.MOD_ID))
                .count();
        helper.assertTrue(total == ids.size(), "advancements of the mod: " + total);
        // The first Pure Steel hands out the guide (never the world start); the World Breaker an Efficiency Upgrade.
        //? if >=26.1 {
        helper.assertTrue(advancements.get(DimensionalFluxMiner.id("root")).value().rewards().loot().size() == 0, "root gives nothing");
        //?} else {
        /*helper.assertTrue(advancements.get(DimensionalFluxMiner.id("root")).value().rewards().loot().isEmpty(), "root gives nothing");
        *///?}
        assertReward(helper, advancements, "steel", "rewards/guide_book");
        assertReward(helper, advancements, "world_drained", "rewards/efficiency_upgrade");
        helper.succeed();
    }

    /** Pure Steel is not common steel: it carries no steel tag and steel of other mods never replaces it. */
    @GameTest(template = "empty_small")
    public static void pureSteelIsNotCommonSteel(GameTestHelper helper) {
        var steelTag = dimensionalfluxminer.registry.DfmTags.Items.common("ingots/steel");
        helper.assertTrue(!new ItemStack(DfmItems.INGOT_STEEL.get()).is(steelTag), "Pure Steel must not be in c:ingots/steel");
        helper.assertTrue(!new ItemStack(DfmItems.INGOT_STEEL.get()).is(dimensionalfluxminer.registry.DfmTags.Items.common("ingots")),
                "Pure Steel must not be in c:ingots");
        ItemStack eye = new ItemStack(DfmItems.ENDER_EYE_REINFORCED.get());
        //? if >=26.1 {
        net.minecraft.core.registries.BuiltInRegistries.ITEM.get(steelTag).ifPresent(set -> set.forEach(foreign -> {
        //?} else {
        /*net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(steelTag).ifPresent(set -> set.forEach(foreign -> {
        *///?}
            ItemStack result = craft(helper, List.of(
                    ItemStack.EMPTY, eye, ItemStack.EMPTY,
                    ItemStack.EMPTY, new ItemStack(foreign), ItemStack.EMPTY,
                    ItemStack.EMPTY, ItemStack.EMPTY, new ItemStack(Items.BOOK)));
            helper.assertTrue(result.isEmpty(), "steel of another mod made the guide: " + foreign.getRegisteredName());
        }));
        helper.succeed();
    }

    private static void assertReward(GameTestHelper helper, ServerAdvancementManager advancements, String advancement, String lootTable) {
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, DimensionalFluxMiner.id(lootTable));
        //? if =26.1.2 {
        helper.assertTrue(advancements.get(DimensionalFluxMiner.id(advancement)).value().rewards().loot().stream().anyMatch(table -> table.equals(key)),
        //?} else if >=26.3 {
        /*helper.assertTrue(advancements.get(DimensionalFluxMiner.id(advancement)).value().rewards().loot().stream().anyMatch(table -> table.is(key)),
        *///?} else {
        /*helper.assertTrue(advancements.get(DimensionalFluxMiner.id(advancement)).value().rewards().loot().contains(key),
        *///?}
                advancement + " does not reward " + lootTable);
        helper.assertTrue(helper.getLevel().getServer().reloadableRegistries().getLootTable(key) != LootTable.EMPTY,
                "loot table missing: " + lootTable);
    }

    /** A book, a Steel Ingot and a Reinforced Eye of Ender, in any arrangement, make the guide; without the steel, nothing. */
    @GameTest(template = "empty_small")
    public static void guideBookIsCraftedFromABookSteelAndAReinforcedEye(GameTestHelper helper) {
        ItemStack eye = new ItemStack(DfmItems.ENDER_EYE_REINFORCED.get());
        ItemStack steel = new ItemStack(DfmItems.INGOT_STEEL.get());
        ItemStack book = new ItemStack(Items.BOOK);
        ItemStack result = craft(helper, List.of(
                ItemStack.EMPTY, eye, ItemStack.EMPTY,
                ItemStack.EMPTY, steel, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, book));
        helper.assertTrue(result.is(DfmItems.GUIDE_BOOK.get()) && result.getCount() == 1, "guide recipe gave " + result);
        ItemStack withoutSteel = craft(helper, List.of(
                ItemStack.EMPTY, eye, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, book));
        helper.assertTrue(withoutSteel.isEmpty(), "book + eye alone gave " + withoutSteel);
        helper.succeed();
    }

    /** DFM always requests Dimensional Flux Shard generation and registers its 3% Overworld resource entry without duplicating overrides. */
    @GameTest(template = "empty_small")
    public static void dimensionalFluxShardGeneratesAndIsInOverworldProfile(GameTestHelper helper) {
        helper.assertTrue(steelframe.api.material.Materials.requested(steelframe.api.material.Materials.DIMENSIONAL_FLUX_SHARD),
                "DFM should request shard generation");
        helper.assertTrue(steelframe.api.material.Materials.generates(steelframe.api.material.Materials.DIMENSIONAL_FLUX_SHARD),
                "shard should generate by default when DFM is installed");
        ServerLevel level = helper.getLevel();
        var profile = dimensionalfluxminer.miner.profile.ResourceProfiles.get(level);
        var shardKey = dimensionalfluxminer.registry.DfmTags.Items.common("dimensional_flux_shard").location();
        List<dimensionalfluxminer.miner.profile.ResourceFamily> matches = profile.families().stream()
                .filter(f -> f.key().equals(shardKey)).toList();
        helper.assertTrue(matches.size() == 1, "expected exactly one c:dimensional_flux_shard family, got " + matches.size());
        var family = matches.getFirst();
        List<net.minecraft.world.item.Item> variants = family.variants().stream()
                .map(dimensionalfluxminer.miner.profile.ResourceFamily.Variant::item).toList();
        helper.assertTrue(variants.contains(steelframe.api.material.Materials.SHARD_ORE_ITEM.get()), "missing stone shard ore");
        helper.assertTrue(variants.contains(steelframe.api.material.Materials.DEEPSLATE_SHARD_ORE_ITEM.get()), "missing deepslate shard ore");
        helper.assertTrue(family.crusherOutput() == steelframe.api.material.Materials.SHARD.get(), "wrong crusher output");
        double share = (double) family.weight() / Math.max(1, profile.totalWeight());
        helper.assertTrue(Math.abs(share - 0.03) < 0.002, "expected ~3% share, got " + share);

        var stoneCrushed = dimensionalfluxminer.crusher.CrusherProcessing.resolve(level,
                new ItemStack(steelframe.api.material.Materials.SHARD_ORE_ITEM.get()), false);
        helper.assertTrue(stoneCrushed.isPresent() && stoneCrushed.get().result().is(steelframe.api.material.Materials.SHARD.get()),
                "stone shard ore should crush to dimensional flux shard");

        // Simulating a duplicate override entry (such as another mod shipping the same entry) must not duplicate or double weight.
        List<dimensionalfluxminer.miner.profile.ProfileOverride> duplicated = new java.util.ArrayList<>(
                dimensionalfluxminer.miner.profile.ResourceProfiles.overrides());
        duplicated.addAll(dimensionalfluxminer.miner.profile.ResourceProfiles.overrides().stream()
                .filter(o -> o.family().map(shardKey::equals).orElse(false)).toList());
        var merged = dimensionalfluxminer.miner.profile.ProfileBuilder.build(level, duplicated,
                dimensionalfluxminer.miner.profile.ResourceProfiles.rules());
        List<dimensionalfluxminer.miner.profile.ResourceFamily> mergedMatches = merged.families().stream()
                .filter(f -> f.key().equals(shardKey)).toList();
        helper.assertTrue(mergedMatches.size() == 1, "duplicate entries must merge into one family");
        double mergedShare = (double) mergedMatches.getFirst().weight() / Math.max(1, merged.totalWeight());
        helper.assertTrue(Math.abs(mergedShare - 0.03) < 0.002, "duplicate entries must not sum weight, got " + mergedShare);
        helper.succeed();
    }

    /** Updated crafting recipes use #c:gems/dimensional_flux_shard; old Conduit, Port-tank, and Diamond-core patterns do not craft. */
    @GameTest(template = "empty_small")
    public static void dimensionalFluxShardRecipesCraftAndOldConduitRecipeIsRemoved(GameTestHelper helper) {
        ItemStack shard = new ItemStack(steelframe.api.material.Materials.SHARD.get());
        ItemStack eye = new ItemStack(DfmItems.ENDER_EYE_REINFORCED.get());
        ItemStack glass = new ItemStack(DfmItems.REINFORCED_STRUCTURAL_GLASS.get());
        ItemStack chassis = new ItemStack(DfmItems.STEEL_CHASSIS.get());
        ItemStack port = new ItemStack(DfmItems.DIMENSIONAL_PORT.get());
        ItemStack steel = new ItemStack(DfmItems.INGOT_STEEL.get());
        ItemStack crystal = new ItemStack(Items.END_CRYSTAL);
        ItemStack pane = new ItemStack(Items.GLASS_PANE);

        ItemStack quantum = craft(helper, List.of(eye, glass, eye, glass, shard, glass, eye, glass, eye));
        helper.assertTrue(quantum.is(DfmItems.QUANTUM_CORE.get()), "quantum core should craft with shard, got " + quantum);
        ItemStack oldQuantum = craft(helper, List.of(eye, glass, eye, glass, new ItemStack(Items.CONDUIT), glass, eye, glass, eye));
        helper.assertTrue(oldQuantum.isEmpty(), "old conduit quantum core recipe must not craft");

        ItemStack tank = craft(helper, List.of(chassis, eye, chassis, shard, glass, shard, chassis, eye, chassis));
        helper.assertTrue(tank.is(DfmItems.DIMENSIONAL_TANK.get()), "dimensional tank should craft with shards, got " + tank);
        ItemStack oldTank = craft(helper, List.of(chassis, eye, chassis, port, glass, port, chassis, eye, chassis));
        helper.assertTrue(oldTank.isEmpty(), "old port-based dimensional tank recipe must not craft");

        ItemStack basicCore = craft(helper, List.of(steel, shard, steel, shard, crystal, shard, steel, shard, steel));
        helper.assertTrue(basicCore.is(DfmItems.BASIC_DIMENSIONAL_CORE.get()), "basic core should craft with shards, got " + basicCore);
        ItemStack oldBasicCore = craft(helper, List.of(steel, new ItemStack(Items.DIAMOND), steel, new ItemStack(Items.DIAMOND), crystal, new ItemStack(Items.DIAMOND), steel, new ItemStack(Items.DIAMOND), steel));
        helper.assertTrue(oldBasicCore.isEmpty(), "old diamond-based basic core recipe must not craft");

        ItemStack dualTank = craft(helper, List.of(eye, shard, eye, tank, chassis, tank, eye, shard, eye));
        helper.assertTrue(dualTank.is(DfmItems.DIMENSIONAL_DUAL_TANK.get()), "dual tank should craft with shards, got " + dualTank);

        ItemStack terminal = craft(helper, List.of(chassis, pane, chassis, pane, shard, pane, chassis, pane, chassis));
        helper.assertTrue(terminal.is(DfmItems.MINER_TERMINAL.get()), "miner terminal should craft with shard, got " + terminal);

        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, List<ItemStack> grid) {
        CraftingInput input = CraftingInput.of(3, 3, grid);
        //? if >=26.1 {
        return dimensionalfluxminer.recipe.Recipes.first(helper.getLevel(), RecipeType.CRAFTING, input)
                .map(holder -> holder.value().assemble(input))
        //?} else {
        /*return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(holder -> holder.value().assemble(input, helper.getLevel().registryAccess()))
        *///?}
                .orElse(ItemStack.EMPTY);
    }
}
