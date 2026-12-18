package dimensionalfluxminer.client.screen;

import dimensionalfluxminer.compat.RecipeViewers;
import dimensionalfluxminer.crusher.CrusherMenu;
import dimensionalfluxminer.crusher.MechanicalCrusherBlockEntity;
import dimensionalfluxminer.machine.AbstractMachineBlockEntity;
import dimensionalfluxminer.machine.side.SideRoute;
import dimensionalfluxminer.machine.side.SideRules;
import dimensionalfluxminer.machine.side.Transmission;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.entity.player.Inventory;
import steelframe.api.screen.ScreenBuilder;
import steelframe.api.screen.Window;
import steelframe.api.widget.EnergyGauge;

/**
 * Crusher: processing mechanism ({@link CrusherLayout}), 2 x 2 output slots, energy bar, side configuration, details,
 * upgrades, rate, redstone and problems tabs.
 */
public class CrusherScreen extends MachineScreen<CrusherMenu> {
    private static final int MECH_X = 33;
    private static final int MECH_Y = 37;
    private static final int ENERGY_Y = 17;
    private static final int OUT_X = CrusherLayout.PIPE_END;
    private static final int OUT_Y = (CrusherLayout.HEIGHT - 36) / 2;
    /** Recipe-selection button (16 x 16, optional integration): centered above the output slots. */
    public static final int RECIPE_BUTTON_X = MECH_X + OUT_X + 10;
    public static final int RECIPE_BUTTON_Y = MECH_Y + OUT_Y - 22;

    private SideConfigWindow sideWindow;
    private Window upgradeWindow;
    private Window detailsWindow;

    public CrusherScreen(CrusherMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, CrusherMenu.INVENTORY_TOP + 82);
    }

    private void ensureWindows() {
        if (sideWindow != null) {
            return;
        }
        sideWindow = new SideConfigWindow(this, "crusher.side_config", SideRules.CRUSHER,
                List.of(Transmission.ITEM, Transmission.ENERGY), menu.pos(),
                Map.of(Transmission.ITEM, new SideConfigWindow.AutomationTab(SideConfigWindow.Automation.ITEMS, List.of(
                        Component.translatable("gui.dimensionalfluxminer.auto_input.help"),
                        Component.translatable("gui.dimensionalfluxminer.auto_eject.help"),
                        Component.translatable("gui.dimensionalfluxminer.crusher.top_note")))));
        upgradeWindow = MachineWindows.upgrade("crusher.upgrades", menu.upgradeSlot());
        detailsWindow = MachineWindows.info("crusher.details", Component.translatable("gui.dimensionalfluxminer.details"),
                () -> {
                    CompoundTag d = data();
                    return List.of(
                            MachineText.statusLine(d, theme()),
                            //? if >=26.1 {
                            Component.translatable("gui.dimensionalfluxminer.rate.tooltip", d.getIntOr("rate", 0)),
                            Component.translatable("gui.dimensionalfluxminer.power_limit", MachineText.fe(d.getLongOr("power", 0L)) + "/t"),
                            Component.translatable("gui.dimensionalfluxminer.throughput", MachineText.number(d.getDoubleOr("ops", 0.0))),
                            //?} else {
                            /*Component.translatable("gui.dimensionalfluxminer.rate.tooltip", d.getInt("rate")),
                            Component.translatable("gui.dimensionalfluxminer.power_limit", MachineText.fe(d.getLong("power")) + "/t"),
                            Component.translatable("gui.dimensionalfluxminer.throughput", MachineText.number(d.getDouble("ops"))),
                            *///?}
                            MachineText.energyLine(d),
                            //? if >=26.1 {
                            Component.translatable("gui.dimensionalfluxminer.auto_input", MachineText.onOff(d.getBooleanOr("auto_input", false))),
                            Component.translatable("gui.dimensionalfluxminer.auto_eject", MachineText.onOff(d.getBooleanOr("auto_eject", false))),
                            //?} else {
                            /*Component.translatable("gui.dimensionalfluxminer.auto_input", MachineText.onOff(d.getBoolean("auto_input"))),
                            Component.translatable("gui.dimensionalfluxminer.auto_eject", MachineText.onOff(d.getBoolean("auto_eject"))),
                            *///?}
                            MachineText.redstone(d));
                });
    }

    @Override
    protected void buildMachine(ScreenBuilder screen) {
        ensureWindows();
        screen.tab(MachineTabs.sideConfig(sideWindow.window()))
                .tab(MachineTabs.detailsLeft(detailsWindow))
                .tab(themeTab())
                .tab(MachineTabs.problems(this))
                .tab(MachineTabs.upgrades(upgradeWindow))
                .tab(MachineTabs.rate(this, AbstractMachineBlockEntity.BUTTON_RATE_CYCLE,
                        AbstractMachineBlockEntity.BUTTON_RATE_CYCLE_BACK, () -> {
                            CompoundTag d = data();
                            //? if >=26.1 {
                            return List.of(
                                    Component.translatable("gui.dimensionalfluxminer.rate.consumption", MachineText.fe(d.getLongOr("power", 0L))),
                                    Component.translatable("gui.dimensionalfluxminer.rate.speed", MachineText.number(d.getDoubleOr("ops", 0.0) * 20)));
                            //?} else {
                            /*return List.of(
                                    Component.translatable("gui.dimensionalfluxminer.rate.consumption", MachineText.fe(d.getLong("power"))),
                                    Component.translatable("gui.dimensionalfluxminer.rate.speed", MachineText.number(d.getDouble("ops") * 20)));
                            *///?}
                        }))
                .tab(MachineTabs.redstone(this));

        screen.home(panel -> {
            panel.paint(c -> {
                CompoundTag d = data();
                //? if >=26.1 {
                boolean operating = "active".equals(d.getStringOr("state", ""));
                double progress = d.getDoubleOr("progress", 0.0);
                //?} else {
                /*boolean operating = "active".equals(d.getString("state"));
                double progress = d.getDouble("progress");
                *///?}
                c.panelText(playerInventoryTitle.getString(), 8, CrusherMenu.INVENTORY_TOP - 11, c.theme().text());
                CrusherLayout.drawMechanism(c, MECH_X, MECH_Y, CrusherLayout.PIPE_END);
                CrusherLayout.drawMill(c, MECH_X, MECH_Y, operating);
                CrusherLayout.drawProgress(c, MECH_X, MECH_Y, operating ? progress : 0);

                if (isWindowOpen(sideWindow.window().key()) && sideWindow.current() == Transmission.ITEM) {
                    SideRoute route = sideWindow.focusedRoute();
                    if (route.insertsItems()) {
                        c.frame(MECH_X + CrusherLayout.INPUT_X - 1, MECH_Y + CrusherLayout.INPUT_Y - 1, 20, 20, route.color());
                    }
                    if (route.extractsItems()) {
                        c.frame(MECH_X + OUT_X - 1, MECH_Y + OUT_Y - 1, 38, 38, SideRoute.ITEM_OUTPUT.color());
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
                    .size(14, 68)
                    .tooltip(() -> MachineText.energyTooltip(data())), 7, ENERGY_Y);

            panel.add(recipeRegion(MECH_X + CrusherLayout.CHAMBER_X, MECH_Y, CrusherLayout.CHAMBER_WIDTH, CrusherLayout.HEIGHT,
                    //? if >=26.1 {
                    () -> new Identifier[]{RecipeViewers.CRUSHING},
                    //?} else {
                    /*() -> new ResourceLocation[]{RecipeViewers.CRUSHING},
                    *///?}
                    () -> {
                        CompoundTag d = data();
                        //? if >=26.1 {
                        double ops = d.getDoubleOr("ops", 0.0);
                        //?} else {
                        /*double ops = d.getDouble("ops");
                        *///?}
                        return List.of(
                                MachineText.statusLine(d, theme()),
                                Component.translatable("gui.dimensionalfluxminer.throughput", MachineText.number(ops)));
                    }), MECH_X + CrusherLayout.CHAMBER_X, MECH_Y);

            panel.add(addQueueSlot(new QueueSlotWidget(
                    MECH_X + CrusherLayout.INPUT_X, MECH_Y + CrusherLayout.INPUT_Y,
                    this::inputQueue, 0, () -> false, this::sendButton,
                    k -> menu.getCarried().isEmpty() ? MechanicalCrusherBlockEntity.BUTTON_TAKE_INPUT
                            : MechanicalCrusherBlockEntity.BUTTON_INSERT_CARRIED,
                    k -> menu.getCarried().isEmpty() ? MechanicalCrusherBlockEntity.BUTTON_TAKE_INPUT_HALF
                            : MechanicalCrusherBlockEntity.BUTTON_INSERT_ONE)
                    .shiftOffset(MechanicalCrusherBlockEntity.BUTTON_SHIFT)
                    .middlePick(creativePick(MechanicalCrusherBlockEntity.BUTTON_PICK_INPUT))
                    .tooltip(() -> inputQueue().slotTooltip(0, "gui.dimensionalfluxminer.crusher.input"))),
                    MECH_X + CrusherLayout.INPUT_X, MECH_Y + CrusherLayout.INPUT_Y);

            for (int i = 0; i < MechanicalCrusherBlockEntity.OUTPUT_KINDS; i++) {
                int ox = MECH_X + OUT_X + (i % 2) * 18;
                int oy = MECH_Y + OUT_Y + (i / 2) * 18;
                int kind = i;
                panel.add(addQueueSlot(new QueueSlotWidget(
                        ox, oy,
                        this::outputQueue, kind, this::outputBlocked, this::sendButton,
                        k -> MechanicalCrusherBlockEntity.BUTTON_TAKE_OUTPUT + k,
                        k -> MechanicalCrusherBlockEntity.BUTTON_TAKE_OUTPUT_HALF + k)
                        .shiftOffset(MechanicalCrusherBlockEntity.BUTTON_SHIFT)
                        .middlePick(creativePick(MechanicalCrusherBlockEntity.BUTTON_PICK_OUTPUT + kind))
                        .tooltip(() -> outputQueue().slotTooltip(kind, "gui.dimensionalfluxminer.crusher.output"))),
                        ox, oy);
            }
        });
    }

    private QueueView inputQueue() {
        var registries = menu.player().registryAccess();
        //? if >=26.1 {
        return QueueView.read(data().getListOrEmpty("input"), registries);
        //?} else {
        /*return QueueView.read(data().getList("input", Tag.TAG_COMPOUND), registries);
        *///?}
    }

    private QueueView outputQueue() {
        var registries = menu.player().registryAccess();
        //? if >=26.1 {
        return QueueView.read(data().getListOrEmpty("output"), registries);
        //?} else {
        /*return QueueView.read(data().getList("output", Tag.TAG_COMPOUND), registries);
        *///?}
    }

    private boolean outputBlocked() {
        //? if >=26.1 {
        return "output_blocked".equals(data().getStringOr("status", ""));
        //?} else {
        /*return "output_blocked".equals(data().getString("status"));
        *///?}
    }
}
