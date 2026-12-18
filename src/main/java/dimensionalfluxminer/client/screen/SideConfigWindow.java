package dimensionalfluxminer.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dimensionalfluxminer.machine.AbstractMachineBlockEntity;
import dimensionalfluxminer.machine.side.RelativeFace;
import dimensionalfluxminer.machine.side.SideConfiguration;
import dimensionalfluxminer.machine.side.SideRoute;
import dimensionalfluxminer.machine.side.SideRules;
import dimensionalfluxminer.machine.side.Transmission;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import steelframe.api.icon.Icon;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.screen.Tab;
import steelframe.api.screen.Window;
import steelframe.api.style.Style;
import steelframe.api.widget.Button;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetState;

/**
 * Steelframe-backed Side Configuration window (156 x 119 content = 135 outer): one tab per transmission on its left
 * edge, six 22 px face buttons (top / left-front-right / back-bottom), Auto Input / Auto Eject title-bar buttons and
 * batch/clear button.
 */
final class SideConfigWindow {
    private static final int SIDE = 22;

    /** The automation a tab controls. */
    enum Automation {
        ITEMS,
        FLUID_OUTPUT,
        FLUID
    }

    /** One tab's automation and the lines explaining it on this machine. */
    record AutomationTab(Automation automation, List<Component> help) {
    }

    private final MachineScreen<?> screen;
    private final SideRules rules;
    private final List<Transmission> transmissions;
    private final BlockPos pos;
    private final Map<Transmission, AutomationTab> automation;
    private final Window window;
    private Transmission current;
    private RelativeFace focused;
    private ItemStack[] neighbors;

    SideConfigWindow(MachineScreen<?> screen, String key, SideRules rules, List<Transmission> transmissions,
                     BlockPos pos, Map<Transmission, AutomationTab> automation) {
        this.screen = screen;
        this.rules = rules;
        this.transmissions = transmissions;
        this.pos = pos;
        this.automation = automation;
        this.current = transmissions.getFirst();
        this.window = buildWindow(key);
    }

    Window window() {
        return window;
    }

    Transmission current() {
        return current;
    }

    /** Route of the face under the mouse in the current tab (slot highlighting), NONE otherwise. */
    SideRoute focusedRoute() {
        if (focused == null) {
            return SideRoute.NONE;
        }
        return config().get(focused, current, profile());
    }

    private int profile() {
        //? if >=26.1 {
        return screen.data().getIntOr("profile", 0);
        //?} else {
        /*return screen.data().getInt("profile");
        *///?}
    }

    private boolean isItemsTab() {
        AutomationTab tab = automation.get(current);
        return tab != null && tab.automation() == Automation.ITEMS;
    }

    private boolean isFluidTab() {
        AutomationTab tab = automation.get(current);
        return tab != null && tab.automation() == Automation.FLUID;
    }

    private boolean isEjectableTab() {
        return automation.get(current) != null;
    }

    private boolean hasInputTab() {
        return isItemsTab() || isFluidTab();
    }

    private boolean inputEnabled() {
        CompoundTag d = screen.data();
        //? if >=26.1 {
        return isItemsTab() ? d.getBooleanOr("auto_input", false) : isFluidTab() && d.getBooleanOr("auto_input_fluid", false);
        //?} else {
        /*return isItemsTab() ? d.getBoolean("auto_input") : isFluidTab() && d.getBoolean("auto_input_fluid");
        *///?}
    }

    private boolean ejectEnabled() {
        CompoundTag d = screen.data();
        //? if >=26.1 {
        return isItemsTab() ? d.getBooleanOr("auto_eject", false) : d.getBooleanOr("auto_eject_fluid", false);
        //?} else {
        /*return isItemsTab() ? d.getBoolean("auto_eject") : d.getBoolean("auto_eject_fluid");
        *///?}
    }

    private Window buildWindow(String key) {
        Window w = Window.of(key, Component.translatable("gui.dimensionalfluxminer.side_config"), 164, 119)
                .titleWhen(() -> Component.translatable("gui.dimensionalfluxminer.side_config.type",
                        Component.translatable(current.translationKey())))
                .onClose(() -> {
                    focused = null;
                    neighbors = null;
                });

        // Steelframe lines up header buttons right-to-left, so add Eject first to place Input on the left.
        w.headerButton(Button.icon(Icons.AUTO_EJECT, () -> screen.sendButton(
                        isItemsTab() ? AbstractMachineBlockEntity.BUTTON_AUTO_EJECT : AbstractMachineBlockEntity.BUTTON_AUTO_EJECT_FLUID))
                .activeWhen(this::ejectEnabled)
                .disabledWhen(() -> !isEjectableTab(), Component.empty())
                .tooltip(() -> automationTooltip(automation.get(current), isEjectableTab(), Component.translatable(
                        isItemsTab() ? "gui.dimensionalfluxminer.auto_eject" : "gui.dimensionalfluxminer.auto_eject_fluid",
                        MachineText.onOff(ejectEnabled())))));

        w.headerButton(Button.icon(Icons.AUTO_INPUT, () -> screen.sendButton(
                        isItemsTab() ? AbstractMachineBlockEntity.BUTTON_AUTO_INPUT : AbstractMachineBlockEntity.BUTTON_AUTO_INPUT_FLUID))
                .activeWhen(this::inputEnabled)
                .disabledWhen(() -> !hasInputTab(), Component.empty())
                .tooltip(() -> automationTooltip(automation.get(current), hasInputTab(), Component.translatable(
                        isItemsTab() ? "gui.dimensionalfluxminer.auto_input" : "gui.dimensionalfluxminer.auto_input_fluid",
                        MachineText.onOff(inputEnabled())))));

        for (Transmission t : transmissions) {
            w.tab(Tab.left(tabIcon(t), Component.translatable(t.translationKey()))
                    .selectedWhen(() -> current == t)
                    .onClick(() -> current = t));
        }

        w.content(panel -> {
            panel.paint(c -> {
                focused = null;
                boolean ejectable = isEjectableTab();
                c.steelframeGlass(42, 9, 80, 12);
                String mode = inputEnabled() ? ejectEnabled() ? "both" : "input" : ejectEnabled() ? "eject" : "off";
                Component statusText = ejectable
                        ? Component.translatable("gui.dimensionalfluxminer.side_config.auto." + mode)
                        : Component.translatable("gui.dimensionalfluxminer.side_config.no_eject");
                c.displayText(statusText.getString(), 45, 11, 74);

                Component hint = Component.translatable("gui.dimensionalfluxminer.side_config.slots");
                int hintW = Math.min(c.font().width(hint), panel.width() - 8);
                c.scrollingPanelText(hint.getString(), (panel.width() - hintW) / 2, 104, hintW, c.theme().textMuted());
            });

            // Hover tip for non-ejectable glass display.
            panel.add(new MachineScreen.RegionWidget(42, 9, 80, 12)
                    .tooltip(() -> isEjectableTab() ? List.of() : List.of(Component.translatable("gui.dimensionalfluxminer.side_config.cant_eject"))),
                    42, 9);

            // Batch/clear button at (136, 77), 18 x 18.
            panel.add(Button.icon(Icons.CLEAR_SIDES, () -> screen.sendButton(batchButtonId(true)))
                    .onRightClick(() -> screen.sendButton(batchButtonId(false)))
                    .size(18, 18)
                    .tooltip(() -> {
                        SideRoute nextTarget = config().batchTarget(current, profile(), true);
                        return MachineScreen.shiftHeld() || nextTarget == SideRoute.NONE
                                ? List.of(Component.translatable("gui.dimensionalfluxminer.side_config.clear"),
                                        Component.translatable("gui.dimensionalfluxminer.side_config.clear_all").withStyle(ChatFormatting.GRAY))
                                : List.of(Component.translatable("gui.dimensionalfluxminer.side_config.increment",
                                        Component.translatable(nextTarget.translationKey()).withColor(nextTarget.color() & 0xFFFFFF)));
                    }),
                    136, 77);

            panel.add(new FaceButton(RelativeFace.UP), 71, 30);
            panel.add(new FaceButton(RelativeFace.LEFT), 48, 53);
            panel.add(new FaceButton(RelativeFace.FRONT), 71, 53);
            panel.add(new FaceButton(RelativeFace.RIGHT), 94, 53);
            panel.add(new FaceButton(RelativeFace.BACK), 48, 76);
            panel.add(new FaceButton(RelativeFace.DOWN), 71, 76);
        });
        return w;
    }

    private int batchButtonId(boolean next) {
        if (MachineScreen.shiftHeld()) {
            return AbstractMachineBlockEntity.BUTTON_SIDE_CLEAR_ALL;
        }
        return AbstractMachineBlockEntity.BUTTON_SIDE_BATCH + current.ordinal() * 2 + (next ? 0 : 1);
    }

    private SideConfiguration config() {
        SideConfiguration config = new SideConfiguration(rules);
        //? if >=26.1 {
        config.load(screen.data().getCompoundOrEmpty("sides"));
        int[] locks = screen.data().getIntArray("node_sides").orElse(new int[0]);
        //?} else {
        /*config.load(screen.data().getCompound("sides"));
        int[] locks = screen.data().getIntArray("node_sides");
        *///?}
        for (Transmission t : Transmission.VALUES) {
            config.setLocks(t, t.ordinal() < locks.length ? locks[t.ordinal()] : 0);
        }
        return config;
    }

    static Icon tabIcon(Transmission t) {
        return switch (t) {
            case ITEM -> Icons.ITEMS;
            case ENERGY -> Icons.ENERGY;
            case REDSTONE -> Icons.REDSTONE_WITH_SIGNAL;
            case EXPERIENCE, FLUID -> Icons.FLUIDS;
        };
    }

    static List<Component> automationTooltip(AutomationTab tab, boolean usable, Component state) {
        List<Component> lines = new ArrayList<>();
        if (tab == null) {
            lines.add(Component.translatable("gui.dimensionalfluxminer.side_config.cant_eject"));
            return lines;
        }
        if (!usable) {
            lines.add(Component.translatable("gui.dimensionalfluxminer.side_config.cant_input"));
            return lines;
        }
        lines.add(state);
        for (Component help : tab.help()) {
            lines.add(help.copy().withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("gui.dimensionalfluxminer.side_config.auto.toggle").withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    private ItemStack neighbor(RelativeFace face) {
        if (neighbors == null) {
            neighbors = neighborItems();
        }
        return neighbors[face.ordinal()];
    }

    private ItemStack[] neighborItems() {
        ItemStack[] result = new ItemStack[RelativeFace.VALUES.length];
        java.util.Arrays.fill(result, ItemStack.EMPTY);
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            return result;
        }
        BlockState self = level.getBlockState(pos);
        if (!self.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return result;
        }
        Direction facing = self.getValue(BlockStateProperties.HORIZONTAL_FACING);
        for (RelativeFace face : RelativeFace.VALUES) {
            Direction side = face.toDirection(facing);
            BlockPos other = pos.relative(side);
            result[face.ordinal()] = NeighborIcon.of(level, other, side.getOpposite());
        }
        return result;
    }

    private final class FaceButton extends Widget<FaceButton> {
        private final RelativeFace face;

        FaceButton(RelativeFace face) {
            super(SIDE, SIDE);
            this.face = face;
            tooltip(this::buildTooltip);
        }

        @Override
        protected boolean focusable() {
            return false;
        }

        @Override
        protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
            SideConfiguration config = config();
            int profile = profile();
            List<SideRoute> allowed = rules.allowed(face, current, profile);
            boolean enabled = !allowed.isEmpty();
            boolean node = config.locked(face, current);
            SideRoute route = enabled ? config.get(face, current, profile) : SideRoute.NONE;
            if (state.hovered()) {
                focused = face;
            }
            WidgetState drawState = !enabled ? new WidgetState(false, false, false, true, false) : state;
            style.button(c, x, y, SIDE, SIDE, drawState);
            if (enabled && route != SideRoute.NONE) {
                int fill = 0xFF000000 | (route.color() & 0xFFFFFF);
                c.fill(x + 2, y + 2, x + SIDE - 2, y + SIDE - 2, fill);
                if (state.showsHover()) {
                    c.fill(x + 2, y + 2, x + SIDE - 2, y + SIDE - 2, 0x33FFFFFF);
                }
            }
            ItemStack item = neighbor(face);
            if (!item.isEmpty()) {
                c.item(item, x + 3, y + 3);
            }
            if (node) {
                c.frame(x, y, SIDE, SIDE, 0xFF52D9DB);
            }
        }

        @Override
        protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
            if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT) {
                return false;
            }
            SideConfiguration config = config();
            int profile = profile();
            List<SideRoute> allowed = rules.allowed(face, current, profile);
            if (allowed.isEmpty()) {
                return false;
            }
            boolean node = config.locked(face, current);
            //? if >=26.1 {
            boolean lanes = node && current == Transmission.ITEM && (screen.data().getIntOr("node_lanes", 0) & (1 << face.ordinal())) != 0;
            //?} else {
            /*boolean lanes = node && current == Transmission.ITEM && (screen.data().getInt("node_lanes") & (1 << face.ordinal())) != 0;
            *///?}
            boolean fixed = allowed.size() < 2 || node && !lanes;
            if (fixed) {
                return false;
            }
            int base = AbstractMachineBlockEntity.BUTTON_SIDE_BASE + face.ordinal() * 16 + current.ordinal() * 2;
            MachineScreen.clickSound();
            screen.sendButton(button == InputConstants.MOUSE_BUTTON_RIGHT ? base + 1 : base);
            return true;
        }

        private List<Component> buildTooltip() {
            SideConfiguration config = config();
            int profile = profile();
            List<SideRoute> allowed = rules.allowed(face, current, profile);
            boolean enabled = !allowed.isEmpty();
            boolean node = config.locked(face, current);
            //? if >=26.1 {
            boolean cable = node && current == Transmission.ITEM && (screen.data().getIntOr("cable_sides", 0) & (1 << face.ordinal())) != 0;
            boolean lanes = node && current == Transmission.ITEM && (screen.data().getIntOr("node_lanes", 0) & (1 << face.ordinal())) != 0;
            //?} else {
            /*boolean cable = node && current == Transmission.ITEM && (screen.data().getInt("cable_sides") & (1 << face.ordinal())) != 0;
            boolean lanes = node && current == Transmission.ITEM && (screen.data().getInt("node_lanes") & (1 << face.ordinal())) != 0;
            *///?}
            boolean fixed = allowed.size() < 2 || node && !lanes;
            SideRoute route = enabled ? config.get(face, current, profile) : SideRoute.NONE;
            ItemStack item = neighbor(face);
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable(face.translationKey()));
            if (enabled) {
                lines.add(Component.translatable(route.translationKey()).withColor(route.color() & 0xFFFFFF));
            } else {
                lines.add(Component.translatable("gui.dimensionalfluxminer.side_locked").withStyle(ChatFormatting.GRAY));
            }
            if (!item.isEmpty()) {
                lines.add(item.getHoverName());
            }
            if (cable) {
                lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port.cable").withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port.cable_note").withStyle(ChatFormatting.GRAY));
            } else if (node) {
                lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port.node").withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable(lanes ? "gui.dimensionalfluxminer.side_config.node_lanes"
                        : "gui.dimensionalfluxminer.miner.port.node_note").withStyle(ChatFormatting.GRAY));
            } else if (enabled) {
                lines.add(Component.translatable(fixed ? "gui.dimensionalfluxminer.side_fixed" : "gui.dimensionalfluxminer.side_click")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return lines;
        }
    }
}
