package dimensionalfluxminer.client.screen;

import dimensionalfluxminer.compat.RecipeViewers;
import dimensionalfluxminer.furnace.ElectricFurnaceBlockEntity;
import dimensionalfluxminer.furnace.ElectricFurnaceMenu;
import dimensionalfluxminer.furnace.ElectricFurnaceMode;
import dimensionalfluxminer.machine.AbstractMachineBlockEntity;
import dimensionalfluxminer.machine.side.SideRoute;
import dimensionalfluxminer.machine.side.SideRules;
import dimensionalfluxminer.machine.side.Transmission;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.entity.player.Inventory;
import steelframe.api.icon.Icon;
import steelframe.api.icon.Icons;
import steelframe.api.screen.ScreenBuilder;
import steelframe.api.screen.Tab;
import steelframe.api.screen.Window;
import steelframe.api.widget.EnergyGauge;

/**
 * Electric Furnace: processing element ({@link ElectricFurnaceLayout}), three heat openings, energy gauge, side
 * configuration, details, auto split, upgrades, rate, mode, redstone and problems tabs.
 */
public class ElectricFurnaceScreen extends MachineScreen<ElectricFurnaceMenu> {
    private static final int WIDTH = 176;
    private static final int HEIGHT = ElectricFurnaceMenu.INVENTORY_TOP + 82;
    private static final int ELEMENT_X = (WIDTH - ElectricFurnaceLayout.WIDTH) / 2;
    private static final int ELEMENT_Y = 20;
    private static final int[] INPUT_X = offset(ElectricFurnaceLayout.INPUT_X);
    private static final int INPUT_Y = ELEMENT_Y + ElectricFurnaceLayout.INPUT_Y;
    private static final int ENERGY_X = 7;
    private static final int ENERGY_Y = 21;
    /** Recipe-selection button (16 x 16, optional integration): right of the element, level with the outputs. */
    public static final int RECIPE_BUTTON_X = ELEMENT_X + ElectricFurnaceLayout.WIDTH + 4;
    public static final int RECIPE_BUTTON_Y = ELEMENT_Y + ElectricFurnaceLayout.OUTPUT_Y + 1;

    static final Icon ICON_SMELTING = Icon.mod("dimensionalfluxminer", "textures/gui/sprites/icon_white/smelting.png", 16, 16);
    private static final String TEX_FURNACE = "dimensionalfluxminer:textures/gui/sprites/icon_white/smelting.png";
    private static final String TEX_ALLOY = "dimensionalfluxminer:textures/gui/sprites/icon_white/smelting_alloy.png";
    private static final String TEX_ALLOY_TERMINAL = "dimensionalfluxminer:textures/gui/sprites/icon_white/smelting_alloy_terminal.png";
    private static final String TEX_ALLOY_FURNACE = "dimensionalfluxminer:textures/gui/sprites/icon_white/smelting_alloy_furnace.png";
    private static final String TEX_SEPARATION = "dimensionalfluxminer:textures/gui/sprites/icon_white/smelting_alloy_furnace_separation.png";

    private static int[] offset(int[] xs) {
        int[] out = new int[xs.length];
        for (int i = 0; i < xs.length; i++) {
            out[i] = ELEMENT_X + xs[i];
        }
        return out;
    }

    private SideConfigWindow sideWindow;
    private Window upgradeWindow;
    private Window detailsWindow;

    public ElectricFurnaceScreen(ElectricFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    private void ensureWindows() {
        if (sideWindow != null) {
            return;
        }
        sideWindow = new SideConfigWindow(this, "electric_furnace.side_config", SideRules.ELECTRIC_FURNACE,
                List.of(Transmission.ITEM, Transmission.ENERGY, Transmission.EXPERIENCE), menu.pos(),
                Map.of(Transmission.ITEM, new SideConfigWindow.AutomationTab(SideConfigWindow.Automation.ITEMS, List.of(
                                Component.translatable("gui.dimensionalfluxminer.auto_input.help"),
                                Component.translatable("gui.dimensionalfluxminer.auto_eject.help"))),
                        Transmission.EXPERIENCE, new SideConfigWindow.AutomationTab(SideConfigWindow.Automation.FLUID_OUTPUT, List.of(
                                Component.translatable("gui.dimensionalfluxminer.electric_furnace.auto_eject_fluid.help")))));
        upgradeWindow = MachineWindows.upgrade("electric_furnace.upgrades", menu.upgradeSlot());
        detailsWindow = MachineWindows.info("electric_furnace.details", Component.translatable("gui.dimensionalfluxminer.details"),
                () -> {
                    CompoundTag d = data();
                    return List.of(
                            MachineText.statusLine(d, theme()),
                            Component.translatable("gui.dimensionalfluxminer.electric_furnace.mode", modeName(d)),
                            //? if >=26.1 {
                            Component.translatable("gui.dimensionalfluxminer.rate.tooltip", d.getIntOr("rate", 0)),
                            Component.translatable("gui.dimensionalfluxminer.power_limit", MachineText.fe(d.getLongOr("power", 0L)) + "/t"),
                            //?} else {
                            /*Component.translatable("gui.dimensionalfluxminer.rate.tooltip", d.getInt("rate")),
                            Component.translatable("gui.dimensionalfluxminer.power_limit", MachineText.fe(d.getLong("power")) + "/t"),
                            *///?}
                            MachineText.energyLine(d),
                            //? if >=26.1 {
                            Component.translatable("gui.dimensionalfluxminer.auto_input", MachineText.onOff(d.getBooleanOr("auto_input", false))),
                            Component.translatable("gui.dimensionalfluxminer.auto_eject", MachineText.onOff(d.getBooleanOr("auto_eject", false))),
                            Component.translatable("gui.dimensionalfluxminer.auto_eject_fluid", MachineText.onOff(d.getBooleanOr("auto_eject_fluid", false))),
                            Component.translatable("gui.dimensionalfluxminer.auto_split", MachineText.onOff(d.getBooleanOr("auto_split", false))),
                            //?} else {
                            /*Component.translatable("gui.dimensionalfluxminer.auto_input", MachineText.onOff(d.getBoolean("auto_input"))),
                            Component.translatable("gui.dimensionalfluxminer.auto_eject", MachineText.onOff(d.getBoolean("auto_eject"))),
                            Component.translatable("gui.dimensionalfluxminer.auto_eject_fluid", MachineText.onOff(d.getBoolean("auto_eject_fluid"))),
                            Component.translatable("gui.dimensionalfluxminer.auto_split", MachineText.onOff(d.getBoolean("auto_split"))),
                            *///?}
                            MachineText.redstone(d));
                });
    }

    @Override
    protected void buildMachine(ScreenBuilder screen) {
        ensureWindows();
        screen.tab(MachineTabs.sideConfig(sideWindow.window()))
                .tab(MachineTabs.detailsLeft(detailsWindow))
                .tab(Tab.left(Icons.SORTING, Component.empty())
                        .selectedWhen(this::autoSplit)
                        .onClick(() -> sendButton(ElectricFurnaceBlockEntity.BUTTON_AUTO_SPLIT))
                        .tooltipWhen(() -> List.of(
                                Component.translatable("gui.dimensionalfluxminer.auto_split", MachineText.onOff(autoSplit())),
                                Component.translatable("gui.dimensionalfluxminer.auto_split.help").withStyle(ChatFormatting.GRAY))))
                .tab(themeTab())
                .tab(MachineTabs.problems(this))
                .tab(MachineTabs.upgrades(upgradeWindow))
                .tab(MachineTabs.rate(this, AbstractMachineBlockEntity.BUTTON_RATE_CYCLE,
                        AbstractMachineBlockEntity.BUTTON_RATE_CYCLE_BACK, () -> {
                            CompoundTag d = data();
                            //? if >=26.1 {
                            return List.of(
                                    Component.translatable("gui.dimensionalfluxminer.rate.consumption", MachineText.fe(d.getLongOr("power", 0L))),
                                    Component.translatable("gui.dimensionalfluxminer.rate.speed_lane", MachineText.number(d.getDoubleOr("lane_speed", 0.0) * 20)));
                            //?} else {
                            /*return List.of(
                                    Component.translatable("gui.dimensionalfluxminer.rate.consumption", MachineText.fe(d.getLong("power"))),
                                    Component.translatable("gui.dimensionalfluxminer.rate.speed_lane", MachineText.number(d.getDouble("lane_speed") * 20)));
                            *///?}
                        }))
                .tab(Tab.right(ICON_SMELTING, Component.empty())
                        .onClick(() -> sendButton(ElectricFurnaceBlockEntity.BUTTON_MODE))
                        .onRightClick(() -> sendButton(ElectricFurnaceBlockEntity.BUTTON_MODE_BACK))
                        .tooltipWhen(() -> List.of(
                                Component.translatable("gui.dimensionalfluxminer.electric_furnace.mode", modeName(data())),
                                Component.translatable("gui.dimensionalfluxminer.electric_furnace.mode.tooltip")
                                        .withStyle(ChatFormatting.DARK_GRAY)))
                        .paintContent((c, x, y, w, h, state) -> {
                            int ix = x + (w - 16) / 2;
                            int iy = y + (h - 16) / 2;
                            int accent = 0xFF000000 | c.theme().accent().displayAccent();
                            switch (mode(data())) {
                                case NORMAL -> c.texture(TEX_FURNACE, ix, iy, 16, 16, 16, 16, 0xFFFFFFFF);
                                case ALLOY -> {
                                    c.texture(TEX_ALLOY, ix, iy, 16, 16, 16, 16, 0xFFFFFFFF);
                                    c.texture(TEX_ALLOY_TERMINAL, ix, iy, 16, 16, 16, 16, accent);
                                }
                                case ALL -> {
                                    c.texture(TEX_ALLOY_FURNACE, ix, iy, 16, 16, 16, 16, 0xFFFFFFFF);
                                    c.texture(TEX_SEPARATION, ix, iy, 16, 16, 16, 16, accent);
                                }
                            }
                        }))
                .tab(MachineTabs.redstone(this));

        screen.home(panel -> {
            panel.paint(c -> {
                CompoundTag d = data();
                ElectricFurnaceLayout.Variant variant = ElectricFurnaceLayout.Variant.of(mode(d));
                //? if >=26.1 {
                boolean operating = "active".equals(d.getStringOr("state", ""));
                boolean alloyRunning = d.getBooleanOr("alloy_running", false);
                double alloyProgress = d.getDoubleOr("alloy_progress", 0.0);
                //?} else {
                /*boolean operating = "active".equals(d.getString("state"));
                boolean alloyRunning = d.getBoolean("alloy_running");
                double alloyProgress = d.getDouble("alloy_progress");
                *///?}
                c.panelText(playerInventoryTitle.getString(), 8, ElectricFurnaceMenu.INVENTORY_TOP - 11, c.theme().text());
                ElectricFurnaceLayout.drawElement(c, ELEMENT_X, ELEMENT_Y, variant);

                if (operating) {
                    if (alloyRunning) {
                        for (int hx : variant.heatX) {
                            ElectricFurnaceLayout.heat(c, ELEMENT_X + hx, ELEMENT_Y + variant.heatY, alloyProgress);
                        }
                    } else {
                        for (int lane = 0; lane < ElectricFurnaceBlockEntity.LANES; lane++) {
                            if (!laneIn(lane).isEmpty()) {
                                //? if >=26.1 {
                                double p = laneTag(lane).getDoubleOr("progress", 0.0);
                                //?} else {
                                /*double p = laneTag(lane).getDouble("progress");
                                *///?}
                                ElectricFurnaceLayout.heat(c, ELEMENT_X + variant.heatX[lane], ELEMENT_Y + variant.heatY, p);
                            }
                        }
                    }
                }

                if (isWindowOpen(sideWindow.window().key()) && sideWindow.current() == Transmission.ITEM) {
                    SideRoute route = sideWindow.focusedRoute();
                    int lane = route.dedicatedLane();
                    if (lane >= 0) {
                        c.frame(INPUT_X[lane] - 1, INPUT_Y - 1, 20, 20, route.color());
                    } else if (route.insertsItems()) {
                        for (int ix : INPUT_X) {
                            c.frame(ix - 1, INPUT_Y - 1, 20, 20, SideRoute.ITEM_INPUT_ALL.color());
                        }
                    }
                    if (route.extractsItems()) {
                        for (int ox : variant.outputX) {
                            c.frame(ELEMENT_X + ox - 1, ELEMENT_Y + ElectricFurnaceLayout.OUTPUT_Y - 1, 20, 20, SideRoute.ITEM_OUTPUT.color());
                        }
                    }
                }
            });

            panel.add(EnergyGauge.of(() -> {
                        CompoundTag d = data();
                        //? if >=26.1 {
                        return EnergyGauge.fraction(d.getLongOr("fe", 0L), Math.max(1, d.getLongOr("fe_capacity", 0L)));
                        //?} else {
                        /*return EnergyGauge.fraction(d.getLong("fe"), Math.max(1, d.getLong("fe_capacity")));
                        *///?}
                    })
                    .inAccent()
                    .tooltip(() -> MachineText.energyTooltip(data())), ENERGY_X, ENERGY_Y);

            panel.add(recipeRegion(ELEMENT_X + ElectricFurnaceLayout.CHAMBER_X, ELEMENT_Y + ElectricFurnaceLayout.CHAMBER_Y,
                    ElectricFurnaceLayout.CHAMBER_W, ElectricFurnaceLayout.CHAMBER_H,
                    () -> {
                        CompoundTag d = data();
                        //? if >=26.1 {
                        boolean alloyRunning = d.getBooleanOr("alloy_running", false);
                        //?} else {
                        /*boolean alloyRunning = d.getBoolean("alloy_running");
                        *///?}
                        return switch (ElectricFurnaceLayout.Variant.of(mode(d))) {
                            //? if >=26.1 {
                            case FURNACE -> new Identifier[]{RecipeViewers.SMELTING};
                            case ALLOY -> new Identifier[]{RecipeViewers.ALLOYING};
                            case ALL -> alloyRunning ? new Identifier[]{RecipeViewers.ALLOYING, RecipeViewers.SMELTING}
                                    : new Identifier[]{RecipeViewers.SMELTING, RecipeViewers.ALLOYING};
                            //?} else {
                            /*case FURNACE -> new ResourceLocation[]{RecipeViewers.SMELTING};
                            case ALLOY -> new ResourceLocation[]{RecipeViewers.ALLOYING};
                            case ALL -> alloyRunning ? new ResourceLocation[]{RecipeViewers.ALLOYING, RecipeViewers.SMELTING}
                                    : new ResourceLocation[]{RecipeViewers.SMELTING, RecipeViewers.ALLOYING};
                            *///?}
                        };
                    },
                    () -> List.of(MachineText.statusLine(data(), theme()))),
                    ELEMENT_X + ElectricFurnaceLayout.CHAMBER_X, ELEMENT_Y + ElectricFurnaceLayout.CHAMBER_Y);

            for (int lane = 0; lane < ElectricFurnaceBlockEntity.LANES; lane++) {
                int index = lane;
                panel.add(addQueueSlot(new QueueSlotWidget(
                        INPUT_X[lane], INPUT_Y,
                        () -> laneIn(index), 0, () -> false, this::sendButton,
                        k -> menu.getCarried().isEmpty() ? ElectricFurnaceBlockEntity.BUTTON_TAKE_INPUT + index
                                : ElectricFurnaceBlockEntity.BUTTON_INSERT_LANE + index,
                        k -> menu.getCarried().isEmpty() ? ElectricFurnaceBlockEntity.BUTTON_TAKE_INPUT_HALF + index
                                : ElectricFurnaceBlockEntity.BUTTON_INSERT_ONE_LANE + index)
                        .shiftOffset(ElectricFurnaceBlockEntity.BUTTON_SHIFT)
                        .middlePick(creativePick(ElectricFurnaceBlockEntity.BUTTON_PICK_INPUT + index))
                        .tooltip(() -> laneIn(index).slotTooltip(0, "gui.dimensionalfluxminer.electric_furnace.input", index + 1))),
                        INPUT_X[lane], INPUT_Y);
            }

            // Output slots for 3-lane variants (FURNACE & ALL).
            for (int i = 0; i < ElectricFurnaceLayout.Variant.ALL.outputX.length; i++) {
                int idx = i;
                int ox = ELEMENT_X + ElectricFurnaceLayout.Variant.ALL.outputX[i];
                int oy = ELEMENT_Y + ElectricFurnaceLayout.OUTPUT_Y;
                panel.add(addQueueSlot(new QueueSlotWidget(
                        ox, oy,
                        () -> laneOut(idx), 0, this::outputBlocked, this::sendButton,
                        k -> ElectricFurnaceBlockEntity.BUTTON_TAKE_OUTPUT + idx,
                        k -> ElectricFurnaceBlockEntity.BUTTON_TAKE_OUTPUT_HALF + idx)
                        .shiftOffset(ElectricFurnaceBlockEntity.BUTTON_SHIFT)
                        .middlePick(creativePick(ElectricFurnaceBlockEntity.BUTTON_PICK_OUTPUT + idx))
                        .visibleWhen(() -> mode(data()) != ElectricFurnaceMode.ALLOY)
                        .tooltip(() -> laneOut(idx).slotTooltip(0, "gui.dimensionalfluxminer.electric_furnace.output", idx + 1))),
                        ox, oy);
            }

            // Output slots for the 2-output ALLOY variant.
            for (int i = 0; i < ElectricFurnaceLayout.Variant.ALLOY.outputX.length; i++) {
                int idx = i;
                int ox = ELEMENT_X + ElectricFurnaceLayout.Variant.ALLOY.outputX[i];
                int oy = ELEMENT_Y + ElectricFurnaceLayout.OUTPUT_Y;
                panel.add(addQueueSlot(new QueueSlotWidget(
                        ox, oy,
                        () -> laneOut(idx), 0, this::outputBlocked, this::sendButton,
                        k -> ElectricFurnaceBlockEntity.BUTTON_TAKE_OUTPUT + idx,
                        k -> ElectricFurnaceBlockEntity.BUTTON_TAKE_OUTPUT_HALF + idx)
                        .shiftOffset(ElectricFurnaceBlockEntity.BUTTON_SHIFT)
                        .middlePick(creativePick(ElectricFurnaceBlockEntity.BUTTON_PICK_OUTPUT + idx))
                        .visibleWhen(() -> mode(data()) == ElectricFurnaceMode.ALLOY)
                        .tooltip(() -> laneOut(idx).slotTooltip(0, idx == 0
                                ? "gui.dimensionalfluxminer.electric_furnace.main_output"
                                : "gui.dimensionalfluxminer.electric_furnace.byproduct", 0))),
                        ox, oy);
            }
        });
    }

    private CompoundTag laneTag(int lane) {
        //? if >=26.1 {
        ListTag lanes = data().getListOrEmpty("lanes");
        return lane < lanes.size() ? lanes.getCompoundOrEmpty(lane) : new CompoundTag();
        //?} else {
        /*ListTag lanes = data().getList("lanes", Tag.TAG_COMPOUND);
        return lane < lanes.size() ? lanes.getCompound(lane) : new CompoundTag();
        *///?}
    }

    private QueueView laneIn(int lane) {
        //? if >=26.1 {
        return QueueView.read(laneTag(lane).getListOrEmpty("in"), menu.player().registryAccess());
        //?} else {
        /*return QueueView.read(laneTag(lane).getList("in", Tag.TAG_COMPOUND), menu.player().registryAccess());
        *///?}
    }

    private QueueView laneOut(int lane) {
        //? if >=26.1 {
        return QueueView.read(laneTag(lane).getListOrEmpty("out"), menu.player().registryAccess());
        //?} else {
        /*return QueueView.read(laneTag(lane).getList("out", Tag.TAG_COMPOUND), menu.player().registryAccess());
        *///?}
    }

    private boolean autoSplit() {
        //? if >=26.1 {
        return data().getBooleanOr("auto_split", false);
        //?} else {
        /*return data().getBoolean("auto_split");
        *///?}
    }

    private boolean outputBlocked() {
        //? if >=26.1 {
        return "output_blocked".equals(data().getStringOr("status", ""));
        //?} else {
        /*return "output_blocked".equals(data().getString("status"));
        *///?}
    }

    private static ElectricFurnaceMode mode(CompoundTag d) {
        try {
            //? if >=26.1 {
            return ElectricFurnaceMode.valueOf(d.getStringOr("mode", ""));
            //?} else {
            /*return ElectricFurnaceMode.valueOf(d.getString("mode"));
            *///?}
        } catch (IllegalArgumentException e) {
            return ElectricFurnaceMode.ALL;
        }
    }

    private static Component modeName(CompoundTag d) {
        return Component.translatable(mode(d).translationKey());
    }
}
