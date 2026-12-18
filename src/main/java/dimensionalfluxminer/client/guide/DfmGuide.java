package dimensionalfluxminer.client.guide;

import dimensionalfluxminer.DimensionalFluxMiner;
import dimensionalfluxminer.compat.RecipeViewers;
import dimensionalfluxminer.crusher.MechanicalCrusherBlockEntity;
import dimensionalfluxminer.furnace.ElectricFurnaceEnergy;
import dimensionalfluxminer.machine.math.MinerProductionCurve;
import dimensionalfluxminer.machine.math.RateScale;
import dimensionalfluxminer.miner.MatterExamples;
import dimensionalfluxminer.miner.MatterValues;
import dimensionalfluxminer.miner.MinerControllerBlockEntity;
import dimensionalfluxminer.miner.MinerLayout;
import dimensionalfluxminer.miner.MinerStructure;
import dimensionalfluxminer.recipe.AlloyingRecipe;
import dimensionalfluxminer.recipe.TankContainerRecipe;
import dimensionalfluxminer.registry.DfmDataMaps;
import dimensionalfluxminer.registry.DfmFluids;
import dimensionalfluxminer.registry.DfmItems;
import dimensionalfluxminer.registry.DfmTags;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
//? if >=26.1 {
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
*///?}
import steelframe.api.guide.Guide;
import steelframe.api.guide.GuideContext;
import steelframe.api.guide.GuideElement;
import steelframe.api.guide.GuidePalette;
import steelframe.api.guide.GuideStructure;
import steelframe.api.guide.Guides;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Styles;
import steelframe.api.widget.WidgetState;

/**
 * The Dimensional Flux Guide built on Steelframe Lib: steel covers, cream pages, violet ribbon, twelve chapters,
 * live rate/matter tables and interactive 3D assembly view.
 */
public final class DfmGuide {
    public static final String ID = "dimensionalfluxminer:guide";
    private static final int STANDARD_RECIPE_TICKS = 200;
    private static final String REACTORS_URL = "https://www.curseforge.com/minecraft/mc-mods/biggerreactors-rework";

    private static final GuidePalette PALETTE = new GuidePalette(
            0xFFD9D3BF, 0xFFF1ECDC, 0xFFA7A192, 0xFF988568,
            0xFF343442, 0xFF424252, 0xFF22232F, 0xFF606374, 0xFF22232F, 0xFF959BAA,
            0xFF9366DE, 0xFFC6A5FF,
            0xFF343442, 0xFF6B44B5, 0xFF706A81, 0xFF0D8080, 0xFFB0402A,
            0xFFF1ECDC, 0xFFC6A5FF);

    private static final Map<String, List<String>> REFERENCES = Map.ofEntries(
            Map.entry("start.welcome", List.of("mechanical_crusher", "electric_furnace")),
            Map.entry("start.path", List.of("mechanical_crusher", "electric_furnace", "minecraft:iron_ingot", "minecraft:coal",
                    "minecraft:calcite", "ingot_steel", "ender_eye_reinforced")),
            Map.entry("materials.steel", List.of("ingot_steel", "electric_furnace", "dust_iron", "dust_coal", "grain_calcite", "slag")),
            Map.entry("materials.slag", List.of("slag", "slag_aggregate", "electric_furnace", "ingot_steel")),
            Map.entry("materials.parts", List.of("quantum_core", "miner_terminal")),
            Map.entry("crusher.ores", List.of("efficiency_upgrade")),
            Map.entry("crusher.dusts", List.of("minecraft:coal", "minecraft:calcite", "ingot_steel")),
            Map.entry("electric_furnace.modes", List.of("slag", "ingot_steel")),
            Map.entry("electric_furnace.bulk", List.of("efficiency_upgrade")),
            Map.entry("electric_furnace.xp", List.of("liquid_experience")),
            Map.entry("electric_furnace.multiply", List.of("mechanical_crusher", "electric_furnace", "minecraft:iron_ingot", "minecraft:gold_ingot",
                    "minecraft:copper_ingot")),
            Map.entry("assembly.layers", List.of("dimensional_port", "steel_chassis", "miner_terminal", "quantum_core",
                    "reinforced_structural_glass", "ventilation_unit")),
            Map.entry("assembly.front", List.of("miner_terminal", "stabilized_dimensional_core")),
            Map.entry("assembly.build", List.of("miner_terminal")),
            Map.entry("miner.matter_ores", List.of("minecraft:diamond", "minecraft:emerald", "minecraft:ancient_debris")),
            Map.entry("miner.matter_upgrade", List.of("efficiency_upgrade")),
            Map.entry("miner.terminal", List.of("miner_terminal")),
            Map.entry("automation.colors", List.of("liquid_experience")),
            Map.entry("automation.auto", List.of("liquid_experience")),
            Map.entry("automation.cables", List.of("stabilized_dimensional_core")),
            Map.entry("tanks.dual", List.of("dimensional_dual_tank")),
            Map.entry("tanks.personal", List.of("minecraft:diamond")),
            Map.entry("tanks.buckets", List.of("minecraft:bucket")),
            Map.entry("tanks.bottles", List.of("minecraft:glass_bottle", "minecraft:experience_bottle", "liquid_experience")),
            Map.entry("tanks.nautilus", List.of("minecraft:calcite", "minecraft:nautilus_shell", "minecraft:conduit", "liquid_experience")),
            Map.entry("tanks.conversions", List.of("minecraft:sponge", "minecraft:wet_sponge", "minecraft:white_concrete_powder")),
            Map.entry("dimensions.overworld", List.of("basic_dimensional_core", "stabilized_dimensional_core")),
            Map.entry("dimensions.nether", List.of("stabilized_dimensional_core")),
            Map.entry("dimensions.end", List.of("stabilized_dimensional_core", "minecraft:end_stone", "minecraft:purpur_block")),
            Map.entry("dimensions.egg", List.of("minecraft:dragon_egg")),
            Map.entry("dimensions.barren", List.of("basic_dimensional_core")),
            Map.entry("dimensions.ores", List.of("minecraft:diamond_ore", "minecraft:quartz")),
            Map.entry("dimensions.obsidian", List.of("minecraft:obsidian")),
            Map.entry("rates.miner_note", List.of("efficiency_upgrade")),
            Map.entry("rates.upgrade", List.of("mechanical_crusher", "electric_furnace")),
            Map.entry("blight.terrain", List.of("corrupted_terracotta", "corrupted_sediment")),
            Map.entry("blight.creatures", List.of("corrupted_water")),
            Map.entry("blight.avoid", List.of("stabilized_dimensional_core")));

    private DfmGuide() {
    }

    /** Registers the guide and its 3D structure model; called on client construction. */
    public static void register() {
        String formedModel = "dimensionalfluxminer:block/dimensional_flux_miner/states/energy_core_basic_idle";
        Guides.model(formedModel);

        Guide.Builder guide = Guide.builder(ID)
                .palette(PALETTE)
                .icon("dimensionalfluxminer:textures/gui/guide_icon.png", 64)
                .book("dimensionalfluxminer:textures/block/guide_book.png");

        chapter(guide, "start", DfmItems.GUIDE_BOOK, c -> c
                .heading("welcome").text("welcome")
                .heading("energy").text("energy")
                .modTip("reactors", "Bigger Reactors Rework", REACTORS_URL)
                .heading("path").text("path")
                .heading("interface").text("interface").text("slots")
                .heading("breaking").text("breaking")
                .heading("guide").text("guide")
                .crafting("guide_book"));

        chapter(guide, "materials", DfmItems.INGOT_STEEL, c -> {
            c.heading("steel").text("steel")
                    .items(DfmItems.DUSTS.get("iron").get(), DfmItems.DUSTS.get("coal").get(),
                            DfmItems.GRAIN_CALCITE.get(), DfmItems.INGOT_STEEL.get(), DfmItems.SLAG.get())
                    .text("slag").crafting("slag_aggregate")
                    .heading("eye").text("eye").crafting("ender_eye_reinforced")
                    .heading("parts").text("parts");
            for (String part : List.of("reinforced_structural_glass", "steel_chassis", "ventilation_unit",
                    "dimensional_port", "quantum_core", "miner_terminal")) {
                c.crafting(part);
            }
            c.heading("cores").crafting("basic_dimensional_core").crafting("stabilized_dimensional_core")
                    .crafting("efficiency_upgrade");
        });

        chapter(guide, "crusher", DfmItems.MECHANICAL_CRUSHER, c -> c
                .item(DfmItems.MECHANICAL_CRUSHER.get(), "about").crafting("mechanical_crusher")
                .heading("ores").text("ores")
                .heading("dusts").text("dusts")
                .heading("slots").text("slots")
                .heading("sides").text("sides")
                .tip("speed")
                .viewer("viewer", RecipeViewers.CRUSHING));

        chapter(guide, "electric_furnace", DfmItems.ELECTRIC_FURNACE, c -> c
                .item(DfmItems.ELECTRIC_FURNACE.get(), "about").crafting("electric_furnace")
                .heading("modes").text("modes")
                .heading("bulk").text("bulk")
                .heading("split").text("split")
                .heading("outputs").text("outputs")
                .heading("lanes").text("lanes")
                .heading("xp").text("xp")
                .viewer("viewer", RecipeViewers.ALLOYING, RecipeViewers.SMELTING)
                .tip("multiply"));

        chapter(guide, "assembly", DfmItems.MINER_TERMINAL, c -> {
            c.chapter.structure(buildMinerStructure(formedModel));
            c.text("intro")
                    .heading("layers").text("layers")
                    .heading("front").text("front")
                    .heading("build").text("build")
                    .warning("power");
        });

        chapter(guide, "miner", DfmItems.BASIC_DIMENSIONAL_CORE, c -> {
            c.heading("how").text("how")
                    .heading("cores").item(DfmItems.BASIC_DIMENSIONAL_CORE.get(), "basic")
                    .item(DfmItems.STABILIZED_DIMENSIONAL_CORE.get(), "stabilized")
                    .text("compare").tip("loaded")
                    .heading("matter").text("matter");
            matterTable(c.chapter);
            c.text("matter_ores").text("matter_upgrade")
                    .heading("terminal").text("terminal")
                    .heading("buttons").text("buttons")
                    .heading("filter").text("filter")
                    .heading("output").text("output");
        });

        chapter(guide, "automation", DfmItems.DIMENSIONAL_PORT, c -> c
                .text("intro")
                .heading("sides").text("sides").text("colors")
                .heading("auto").text("auto")
                .heading("redstone").text("redstone")
                .heading("cables").text("cables"));

        chapter(guide, "tanks", DfmItems.DIMENSIONAL_TANK, c -> c
                .item(DfmItems.DIMENSIONAL_TANK.get(), "about").crafting("dimensional_tank")
                .text("containers").text("bottles").tankConversion("fill_experience_bottle")
                .text("nautilus").tankConversion("fill_nautilus_shell").text("conversions")
                .heading("dual").item(DfmItems.DIMENSIONAL_DUAL_TANK.get(), "dual").crafting("dimensional_dual_tank")
                .heading("code").text("code").text("code_change").text("local").text("clear")
                .heading("personal").text("personal")
                .heading("buckets").text("buckets").text("bucket_mode")
                .heading("pipes").text("pipes").text("pipes_dual")
                .heading("display").text("display")
                .tip("break")
                .heading("creative").item(DfmItems.CREATIVE_DIMENSIONAL_TANK.get(), "creative"));

        chapter(guide, "dimensions", () -> Items.CRYING_OBSIDIAN, c -> c
                .text("intro")
                .heading("overworld").cycling(MatterExamples.OVERWORLD).text("overworld")
                .heading("nether").cycling(MatterExamples.NETHER).text("nether")
                .heading("end").cycling(MatterExamples.END).text("end")
                .item(Items.DRAGON_EGG, "egg")
                .heading("barren").text("barren")
                .tip("discover")
                .heading("ores").text("ores")
                .item(Items.OBSIDIAN, "obsidian")
                .heading("modded").text("modded")
                .tip("table"));

        chapter(guide, "rates", DfmItems.EFFICIENCY_UPGRADE, c -> {
            c.text("intro").text("buffer").heading("miner");
            minerTable(c.chapter);
            c.text("miner_note").heading("crusher");
            crusherTable(c.chapter);
            c.text("crusher_note").heading("electric_furnace");
            electricFurnaceTable(c.chapter);
            c.text("electric_furnace_note").heading("alloy");
            alloyTable(c.chapter);
            c.text("alloy_note").heading("upgrade").item(DfmItems.EFFICIENCY_UPGRADE.get(), "upgrade_about")
                    .text("upgrade").text("settings");
        });

        chapter(guide, "blight", DfmItems.CORRUPTED_GRASS, c -> c
                .text("intro")
                .itemsAndFluids(List.of(DfmItems.CORRUPTED_GRASS.get(), DfmItems.CORRUPTED_DIRT.get(),
                        DfmItems.CORRUPTED_STONE.get(), DfmItems.CORRUPTED_TERRACOTTA.get(), DfmItems.CORRUPTED_SEDIMENT.get(),
                        DfmItems.CORRUPTED_GRASS_PLANT.get(), DfmItems.CORRUPTED_TALL_GRASS.get()),
                        List.of(DfmFluids.CORRUPTED_WATER))
                .heading("terrain").text("terrain")
                .heading("water").text("water")
                .heading("creatures").text("creatures")
                .heading("protection").text("protection")
                .tip("avoid"));

        chapter(guide, "trouble", () -> Items.REDSTONE_TORCH, c -> c
                .text("intro")
                .heading("miner").text("miner")
                .heading("machines").text("machines")
                .tip("energy"));

        Guides.register(guide.build());
    }

    private static GuideStructure buildMinerStructure(String formedModel) {
        GuideStructure.Builder sb = GuideStructure.builder();
        for (MinerLayout.Slot slot : MinerLayout.BASE_SLOTS) {
            sb.block(slot.dx(), slot.dy(), slot.dz(), () -> blockState(slot.part()), partKey(slot.part()));
        }
        for (MinerLayout.Part part : MinerLayout.Part.values()) {
            sb.part(partKey(part), Component.translatable("guide.dimensionalfluxminer.part." + partKey(part)),
                    () -> new ItemStack(MinerStructure.blockFor(part)));
        }
        return sb.formed(formedModel, 0, -1, 0, 180).build();
    }

    private static String partKey(MinerLayout.Part part) {
        return part.name().toLowerCase(Locale.ROOT);
    }

    private static BlockState blockState(MinerLayout.Part part) {
        BlockState state = MinerStructure.blockFor(part).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        }
        return state;
    }

    private static void minerTable(Guide.Chapter chapter) {
        chapter.table(headers("level", "fe", "ores", "dm"), new float[]{0.6F, 1.2F, 1.2F, 1.0F}, () -> {
            MinerProductionCurve curve = MinerControllerBlockEntity.curve();
            List<List<String>> rows = new ArrayList<>();
            for (int level = RateScale.MIN_LEVEL; level <= RateScale.MAX_LEVEL; level++) {
                double perSecond = curve.levelRate(level) * 20;
                rows.add(List.of(Integer.toString(level), compact(RateScale.powerLimit(curve.levelPower(level))),
                        tableNumber(perSecond), tableNumber(perSecond * 2)));
            }
            return rows;
        });
    }

    private static void crusherTable(Guide.Chapter chapter) {
        chapter.table(headers("level", "fe", "fe_upgrade", "operations"), new float[]{0.6F, 1.1F, 1.3F, 1.2F}, () -> {
            List<List<String>> rows = new ArrayList<>();
            for (int level = RateScale.MIN_LEVEL; level <= RateScale.MAX_LEVEL; level++) {
                double ops = MechanicalCrusherBlockEntity.operationsPerTick(level);
                rows.add(List.of(Integer.toString(level),
                        compact(RateScale.powerLimit(RateScale.power(ops, MechanicalCrusherBlockEntity.energyPerOperation(level, false)))),
                        compact(RateScale.powerLimit(RateScale.power(ops, MechanicalCrusherBlockEntity.energyPerOperation(level, true)))),
                        tableNumber(ops * 20)));
            }
            return rows;
        });
    }

    private static void electricFurnaceTable(Guide.Chapter chapter) {
        chapter.table(headers("level", "fe", "fe_upgrade", "lane"), new float[]{0.6F, 1.0F, 1.2F, 1.1F}, () -> {
            List<List<String>> rows = new ArrayList<>();
            for (int level = RateScale.MIN_LEVEL; level <= RateScale.MAX_LEVEL; level++) {
                double lane = ElectricFurnaceEnergy.laneOperationsPerTick(level, STANDARD_RECIPE_TICKS) * 20;
                rows.add(List.of(Integer.toString(level),
                        compact(RateScale.powerLimit(ElectricFurnaceEnergy.furnaceStandardPower(level, false))),
                        compact(RateScale.powerLimit(ElectricFurnaceEnergy.furnaceStandardPower(level, true))),
                        tableNumber(lane)));
            }
            return rows;
        });
    }

    private static void alloyTable(Guide.Chapter chapter) {
        chapter.table(headers("level", "fe", "fe_upgrade", "operations"), new float[]{0.6F, 1.0F, 1.2F, 1.1F}, () -> {
            List<List<String>> rows = new ArrayList<>();
            for (int level = RateScale.MIN_LEVEL; level <= RateScale.MAX_LEVEL; level++) {
                double executions = ElectricFurnaceEnergy.laneOperationsPerTick(level, AlloyingRecipe.DEFAULT_PROCESSING_TICKS);
                rows.add(List.of(Integer.toString(level),
                        compact(RateScale.powerLimit(executions * ElectricFurnaceEnergy.alloyEnergyPerUnit(level, false))),
                        compact(RateScale.powerLimit(executions * ElectricFurnaceEnergy.alloyEnergyPerUnit(level, true))),
                        tableNumber(executions * 20)));
            }
            return rows;
        });
    }

    private static void matterTable(Guide.Chapter chapter) {
        chapter.table(headers("item", "dimension", "dm_value", "dm_upgrade"), new float[]{1.7F, 1.3F, 0.6F, 1.0F}, () -> {
            record Row(String name, int dimensionOrder, String dimension, int units) {
            }
            List<Row> list = new ArrayList<>();
            for (var entry : BuiltInRegistries.ITEM.getDataMap(DfmDataMaps.MATTER_VALUE).entrySet()) {
                //? if >=26.1 {
                ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(entry.getKey()));
                //?} else {
                /*ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(entry.getKey()));
                *///?}
                if (stack.isEmpty() || stack.is(DfmTags.Items.common("ores"))) continue;
                if (stack.is(net.minecraft.tags.ItemTags.TERRACOTTA) && !stack.is(Items.TERRACOTTA)) continue;
                DfmDataMaps.MatterValue value = entry.getValue();
                //? if >=26.1 {
                String dimensionId = value.dimensions().isEmpty() ? "any" : value.dimensions().getFirst().identifier().getPath();
                //?} else {
                /*String dimensionId = value.dimensions().isEmpty() ? "any" : value.dimensions().getFirst().location().getPath();
                *///?}
                list.add(new Row(stack.getHoverName().getString(), dimensionOrder(dimensionId),
                        Component.translatable("guide.dimensionalfluxminer.dimension." + dimensionId).getString(), value.units()));
            }
            list.sort(Comparator.comparingInt(Row::dimensionOrder).thenComparing(Row::units, Comparator.reverseOrder())
                    .thenComparing(Row::name));
            List<List<String>> rows = new ArrayList<>();
            for (Row row : list) {
                rows.add(List.of(row.name(), row.dimension(), tableNumber(row.units() / (double) MatterValues.UNITS_PER_DM),
                        tableNumber(MatterValues.matterInputUnits(row.units(), true) / (double) MatterValues.UNITS_PER_DM)));
            }
            return rows;
        });
    }

    private static int dimensionOrder(String dimension) {
        return switch (dimension) {
            case "overworld" -> 0;
            case "the_nether" -> 1;
            case "the_end" -> 2;
            default -> 3;
        };
    }

    private static List<Component> headers(String... keys) {
        List<Component> list = new ArrayList<>();
        for (String key : keys) {
            list.add(Component.translatable("guide.dimensionalfluxminer.table." + key));
        }
        return list;
    }

    private static String compact(long value) {
        if (value < 1000) return Long.toString(value);
        if (value < 1_000_000) return trim(value / 1000.0) + "k";
        if (value < 1_000_000_000L) return trim(value / 1_000_000.0) + "M";
        return trim(value / 1_000_000_000.0) + "G";
    }

    private static String trim(double v) {
        return v >= 100 ? String.format(Locale.ROOT, "%.0f", v) : String.format(Locale.ROOT, "%.1f", v);
    }

    private static String tableNumber(double value) {
        String text;
        if (value >= 100) text = String.format(Locale.ROOT, "%.0f", value);
        else if (value >= 10) text = String.format(Locale.ROOT, "%.1f", value);
        else if (value >= 1) text = String.format(Locale.ROOT, "%.2f", value);
        else text = String.format(Locale.ROOT, "%.3f", value);
        if (text.contains(".")) text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        return text;
    }

    private static void chapter(Guide.Builder guide, String id, Supplier<? extends ItemLike> icon, Consumer<Chapter> content) {
        guide.chapter(id, () -> new ItemStack(icon.get()), chapter -> content.accept(new Chapter(id, chapter)));
    }

    private static final class Chapter {
        private final String id;
        final Guide.Chapter chapter;

        Chapter(String id, Guide.Chapter chapter) {
            this.id = id;
            this.chapter = chapter;
        }

        private String key(String kind, String name) {
            return "guide.dimensionalfluxminer." + id + "." + kind + name;
        }

        Chapter heading(String name) {
            chapter.heading(key("h.", name));
            return this;
        }

        Chapter text(String name) {
            chapter.text(key("", name), REFERENCES.getOrDefault(id + "." + name, List.of()).toArray(String[]::new));
            return this;
        }

        Chapter tip(String name) {
            chapter.tip("guide.dimensionalfluxminer.tip", key("", name));
            return this;
        }

        Chapter warning(String name) {
            chapter.warning("guide.dimensionalfluxminer.warning", key("", name));
            return this;
        }

        Chapter modTip(String name, String mod, String url) {
            chapter.link(mod, key("", name), url);
            return this;
        }

        Chapter item(ItemLike item, String name) {
            chapter.item(() -> new ItemStack(item), key("", name));
            return this;
        }

        Chapter items(ItemLike... items) {
            List<ItemLike> list = List.of(items);
            chapter.items(() -> list.stream().map(ItemStack::new).toList());
            return this;
        }

        Chapter itemsAndFluids(List<ItemLike> items, List<Supplier<? extends Fluid>> fluids) {
            chapter.add(new ItemsAndFluids(items, fluids));
            return this;
        }

        Chapter cycling(List<? extends List<? extends ItemLike>> slots) {
            chapter.add(new CyclingItems(slots));
            return this;
        }

        Chapter crafting(String recipe) {
            chapter.crafting(recipe);
            return this;
        }

        Chapter tankConversion(String recipe) {
            chapter.add(new TankConversion("tank_container/" + recipe));
            return this;
        }

        //? if >=26.1 {
        Chapter viewer(String name, Identifier... categories) {
        //?} else {
        /*Chapter viewer(String name, ResourceLocation... categories) {
        *///?}
            chapter.add(new ViewerButton(Component.translatable(key("", name)), categories));
            return this;
        }
    }

    /** Mod link override: keeps "Bigger Reactors Rework" literal title as the tip heading. */
    private record ItemsAndFluids(List<ItemLike> items, List<Supplier<? extends Fluid>> fluids) implements GuideElement {
        private static int perRow(int width) {
            return Math.max(1, (width + 2) / 20);
        }

        @Override
        public int height(GuideContext guide, int width) {
            int count = items.size() + fluids.size();
            return ((count + perRow(width) - 1) / perRow(width)) * 20;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            int per = perRow(width);
            for (int i = 0; i < items.size() + fluids.size(); i++) {
                int sx = x + (i % per) * 20;
                int sy = y + (i / per) * 20;
                if (i < items.size()) {
                    guide.itemSlot(canvas, new ItemStack(items.get(i)), sx, sy, mouseX, mouseY);
                } else {
                    fluidSlot(guide, canvas, new FluidStack(fluids.get(i - items.size()).get(), 1000), false, sx, sy, mouseX, mouseY);
                }
            }
        }
    }

    /** A row of slots cycling through block variants once per second. */
    private record CyclingItems(List<? extends List<? extends ItemLike>> slots) implements GuideElement {
        private static int perRow(int width) {
            return Math.max(1, (width + 2) / 20);
        }

        @Override
        public int height(GuideContext guide, int width) {
            return ((slots.size() + perRow(width) - 1) / perRow(width)) * 20;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            long tick = System.currentTimeMillis() / 1000;
            int per = perRow(width);
            for (int i = 0; i < slots.size(); i++) {
                List<? extends ItemLike> variants = slots.get(i);
                ItemStack stack = new ItemStack(variants.get((int) (tick % variants.size())));
                guide.itemSlot(canvas, stack, x + (i % per) * 20, y + (i / per) * 20, mouseX, mouseY);
            }
        }
    }

    /** Tank conversion card read from the current datapack recipes. */
    private record TankConversion(String recipePath) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 32;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            Level level = Minecraft.getInstance().level;
            //? if >=26.1 {
            RecipeHolder<?> holder = level == null ? null : dimensionalfluxminer.recipe.Recipes.byKey(level,
                    ResourceKey.create(Registries.RECIPE, DimensionalFluxMiner.id(recipePath))).orElse(null);
            //?} else {
            /*RecipeHolder<?> holder = level == null ? null : level.getRecipeManager().byKey(DimensionalFluxMiner.id(recipePath)).orElse(null);
            *///?}
            if (holder == null || !(holder.value() instanceof TankContainerRecipe recipe)) {
                guide.fittedText(canvas, Component.translatable("guide.dimensionalfluxminer.recipe_missing"), x, y + 4, width,
                        guide.palette().muted(), false);
                return;
            }
            ItemStack result = recipe.result();
            guide.fittedText(canvas, result.getHoverName(), x, y + 1, width, guide.palette().heading(), false);
            List<FluidStack> fluids = recipe.fluids();
            FluidStack fluid = fluids.get((int) ((System.currentTimeMillis() / 1000) % fluids.size()));
            int start = x + Math.max(0, (width - 98) / 2);
            int row = y + 13;
            ItemStack ingredientStack = cycle(recipe.ingredient());
            if (recipe.filling()) {
                fluidSlot(guide, canvas, fluid, true, start, row, mouseX, mouseY);
                guide.fittedText(canvas, Component.literal("+"), start + 22, row + 5, 12, guide.palette().heading(), true);
                guide.itemSlot(canvas, ingredientStack, start + 36, row, mouseX, mouseY);
                guide.fittedText(canvas, Component.literal("="), start + 60, row + 5, 16, guide.palette().heading(), true);
                guide.itemSlot(canvas, result, start + 80, row, mouseX, mouseY);
            } else {
                guide.itemSlot(canvas, ingredientStack, start, row, mouseX, mouseY);
                guide.fittedText(canvas, Component.literal("="), start + 22, row + 5, 16, guide.palette().heading(), true);
                guide.itemSlot(canvas, result, start + 42, row, mouseX, mouseY);
                guide.fittedText(canvas, Component.literal("+"), start + 64, row + 5, 12, guide.palette().heading(), true);
                fluidSlot(guide, canvas, fluid, true, start + 80, row, mouseX, mouseY);
            }
        }

        private static ItemStack cycle(Ingredient ingredient) {
            //? if >=26.1 {
            ItemStack[] options = dimensionalfluxminer.recipe.Recipes.stacks(ingredient);
            //?} else {
            /*ItemStack[] options = ingredient.getItems();
            *///?}
            if (options.length == 0) return ItemStack.EMPTY;
            return options[(int) ((System.currentTimeMillis() / 1000) % options.length)];
        }
    }

    /** Button opening machine recipe categories in the active recipe viewer. */
    private static final class ViewerButton implements GuideElement {
        private final Component label;
        //? if >=26.1 {
        private final Identifier[] categories;

        ViewerButton(Component label, Identifier... categories) {
        //?} else {
        /*private final ResourceLocation[] categories;

        ViewerButton(Component label, ResourceLocation... categories) {
        *///?}
            this.label = label;
            this.categories = categories;
        }

        @Override
        public int height(GuideContext guide, int width) {
            return RecipeViewers.available() ? 16 : 0;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            if (!RecipeViewers.available()) return;
            int w = buttonWidth(guide, width);
            boolean hover = !guide.turning() && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 15;
            WidgetState state = new WidgetState(hover, false, false, false, false);
            Styles.STEELFRAME.button(canvas, x, y, w, 15, state);
            guide.fittedText(canvas, label, x + 3, y + 4, w - 6, 0xFFFFFFFF, true);
        }

        private int buttonWidth(GuideContext guide, int width) {
            return Math.min(width, guide.font().width(label) + 16);
        }

        @Override
        public boolean click(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, int button) {
            if (!RecipeViewers.available() || mouseX < x || mouseX >= x + buttonWidth(guide, width) || mouseY < y || mouseY >= y + 15) {
                return false;
            }
            guide.playClick();
            RecipeViewers.show(categories);
            return true;
        }
    }

    private static void fluidSlot(GuideContext guide, Canvas canvas, FluidStack stack, boolean showAmount,
                                  int x, int y, int mouseX, int mouseY) {
        canvas.slot(x, y, 18, 18);
        Fluid fluid = stack.getFluid();
        //? if >=26.1 {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int tint = model.fluidTintSource() != null ? model.fluidTintSource().colorAsStack(stack) : 0xFFFFFFFF;
        int color = ARGB.color(255, tint);
        Identifier atlas = sprite.atlasLocation();
        //?} else {
        /*IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid);
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(stack));
        int tint = ext.getTintColor(stack);
        int color = 0xFF000000 | (tint & 0xFFFFFF);
        ResourceLocation atlas = InventoryMenu.BLOCK_ATLAS;
        *///?}
        int spriteW = sprite.contents().width(), spriteH = sprite.contents().height();
        int atlasW = Math.round(spriteW / (sprite.getU1() - sprite.getU0()));
        int atlasH = Math.round(spriteH / (sprite.getV1() - sprite.getV0()));
        canvas.texture(atlas, x + 1, y + 1, 16, 16, sprite.getU0() * atlasW, sprite.getV0() * atlasH,
                spriteW, spriteH, atlasW, atlasH, color);
        if (mouseX >= x + 1 && mouseX < x + 17 && mouseY >= y + 1 && mouseY < y + 17) {
            canvas.fill(x + 1, y + 1, x + 17, y + 17, 0x80FFFFFF);
            Component tip = showAmount
                    ? stack.getHoverName().copy().append(" (" + stack.getAmount() + " mB)")
                    : fluid.getFluidType().getDescription();
            guide.hoverText(tip);
        }
    }
}
