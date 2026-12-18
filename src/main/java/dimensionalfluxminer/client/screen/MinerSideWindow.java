package dimensionalfluxminer.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dimensionalfluxminer.machine.side.SideRoute;
import dimensionalfluxminer.machine.side.Transmission;
import dimensionalfluxminer.miner.MinerControllerBlockEntity;
import dimensionalfluxminer.miner.MinerLayout;
import dimensionalfluxminer.miner.MinerPorts;
import dimensionalfluxminer.miner.MinerStructure;
import java.util.ArrayList;
import java.util.List;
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
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.screen.Tab;
import steelframe.api.screen.Window;
import steelframe.api.style.Style;
import steelframe.api.widget.Button;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetState;

/**
 * Steelframe-backed Side Configuration of the Dimensional Flux Miner (156 x 130 content = 146 outer): the nine port
 * faces of the lower layer seen from above, with Items and Energy tabs, Auto Input / Auto Eject top-bar switches and
 * port reset button.
 */
final class MinerSideWindow {
    static final int OUTPUT_COLOR = 0xF08A24;
    static final int MATTER_COLOR = 0xA05CF0;
    static final int ENERGY_COLOR = SideRoute.ENERGY_INPUT.color() & 0xFFFFFF;
    private static final int SIDE = 20;
    private static final int STEP = 21;
    private static final int[][] POSITIONS = new int[MinerPorts.Face.VALUES.length][];

    static {
        int top = 42 - 16;
        int left = 27;
        int right = 111;
        POSITIONS[MinerPorts.Face.REAR_WEST.ordinal()] = new int[]{48, top};
        POSITIONS[MinerPorts.Face.REAR_CENTER.ordinal()] = new int[]{48 + STEP, top};
        POSITIONS[MinerPorts.Face.REAR_EAST.ordinal()] = new int[]{48 + 2 * STEP, top};
        POSITIONS[MinerPorts.Face.WEST_REAR.ordinal()] = new int[]{left, top + STEP};
        POSITIONS[MinerPorts.Face.WEST_CENTER.ordinal()] = new int[]{left, top + 2 * STEP};
        POSITIONS[MinerPorts.Face.WEST_FRONT.ordinal()] = new int[]{left, top + 3 * STEP};
        POSITIONS[MinerPorts.Face.EAST_REAR.ordinal()] = new int[]{right, top + STEP};
        POSITIONS[MinerPorts.Face.EAST_CENTER.ordinal()] = new int[]{right, top + 2 * STEP};
        POSITIONS[MinerPorts.Face.EAST_FRONT.ordinal()] = new int[]{right, top + 3 * STEP};
    }

    private final MachineScreen<?> screen;
    private final BlockPos terminal;
    private final Window window;
    private Transmission current = Transmission.ITEM;
    private ItemStack[] neighbors;

    MinerSideWindow(MachineScreen<?> screen, BlockPos terminal) {
        this.screen = screen;
        this.terminal = terminal;
        this.window = buildWindow();
    }

    Window window() {
        return window;
    }

    private boolean isItems() {
        return current == Transmission.ITEM;
    }

    private boolean inputEnabled() {
        //? if >=26.1 {
        return screen.data().getBooleanOr("auto_input", false);
        //?} else {
        /*return screen.data().getBoolean("auto_input");
        *///?}
    }

    private boolean ejectEnabled() {
        //? if >=26.1 {
        return screen.data().getBooleanOr("auto_eject", false);
        //?} else {
        /*return screen.data().getBoolean("auto_eject");
        *///?}
    }

    private MinerPorts ports() {
        MinerPorts ports = new MinerPorts();
        //? if >=26.1 {
        ports.load(screen.data().getCompoundOrEmpty("ports"));
        //?} else {
        /*ports.load(screen.data().getCompound("ports"));
        *///?}
        return ports;
    }

    private Window buildWindow() {
        Window w = Window.of("miner.side_config", Component.translatable("gui.dimensionalfluxminer.side_config"), 156, 130)
                .titleWhen(() -> Component.translatable("gui.dimensionalfluxminer.side_config.type",
                        Component.translatable(current.translationKey())))
                .onClose(() -> neighbors = null);

        w.headerButton(Button.icon(Icons.AUTO_EJECT, () -> screen.sendButton(MinerControllerBlockEntity.BUTTON_AUTO_EJECT))
                .activeWhen(this::ejectEnabled)
                .disabledWhen(() -> !isItems(), Component.empty())
                .tooltip(() -> switchTooltip(isItems(),
                        Component.translatable("gui.dimensionalfluxminer.auto_eject", MachineText.onOff(ejectEnabled())),
                        "gui.dimensionalfluxminer.miner.auto_eject.note")));

        w.headerButton(Button.icon(Icons.AUTO_INPUT, () -> screen.sendButton(MinerControllerBlockEntity.BUTTON_AUTO_INPUT))
                .activeWhen(this::inputEnabled)
                .disabledWhen(() -> !isItems(), Component.empty())
                .tooltip(() -> switchTooltip(isItems(),
                        Component.translatable("gui.dimensionalfluxminer.auto_input", MachineText.onOff(inputEnabled())),
                        "gui.dimensionalfluxminer.miner.auto_input.note")));

        for (Transmission t : new Transmission[]{Transmission.ITEM, Transmission.ENERGY}) {
            w.tab(Tab.left(SideConfigWindow.tabIcon(t), Component.translatable(t.translationKey()))
                    .selectedWhen(() -> current == t)
                    .onClick(() -> current = t));
        }

        w.content(panel -> {
            panel.paint(c -> {
                c.steelframeGlass(38, 6, 80, 12);
                Component screenText;
                if (isItems()) {
                    String mode = inputEnabled() ? ejectEnabled() ? "both" : "input" : ejectEnabled() ? "eject" : "off";
                    screenText = Component.translatable("gui.dimensionalfluxminer.side_config.auto." + mode);
                } else {
                    screenText = Component.translatable(ports().energyManual()
                            ? "gui.dimensionalfluxminer.miner.energy.manual"
                            : "gui.dimensionalfluxminer.miner.energy.auto");
                }
                c.displayText(screenText.getString(), 41, 8, 74);

                Component hint = Component.translatable("gui.dimensionalfluxminer.side_config.slots");
                int hintW = Math.min(c.font().width(hint), panel.width() - 8);
                c.scrollingPanelText(hint.getString(), (panel.width() - hintW) / 2, 116, hintW, c.theme().textMuted());
            });

            panel.add(Button.icon(Icons.CLEAR_SIDES, () -> screen.sendButton(isItems()
                            ? MinerControllerBlockEntity.BUTTON_PORTS_CLEAR_ITEMS
                            : MinerControllerBlockEntity.BUTTON_PORTS_RESET_ENERGY))
                    .size(18, 18)
                    .tooltip(() -> List.of(Component.translatable(isItems()
                            ? "gui.dimensionalfluxminer.miner.ports.clear_items"
                            : "gui.dimensionalfluxminer.miner.ports.reset_energy"))),
                    132, 92);

            for (MinerPorts.Face face : MinerPorts.Face.VALUES) {
                int[] p = POSITIONS[face.ordinal()];
                panel.add(new PortButton(face), p[0], p[1]);
            }
        });
        return w;
    }

    private static List<Component> switchTooltip(boolean items, Component state, String noteKey) {
        if (!items) {
            return List.of(Component.translatable("gui.dimensionalfluxminer.side_config.cant_eject"));
        }
        return List.of(state, Component.translatable(noteKey).withStyle(ChatFormatting.GRAY),
                Component.translatable("gui.dimensionalfluxminer.side_config.auto.toggle").withStyle(ChatFormatting.DARK_GRAY));
    }

    private ItemStack neighbor(MinerPorts.Face face) {
        if (neighbors == null) {
            neighbors = neighborItems();
        }
        return neighbors[face.ordinal()];
    }

    private ItemStack[] neighborItems() {
        ItemStack[] result = new ItemStack[MinerPorts.Face.VALUES.length];
        java.util.Arrays.fill(result, ItemStack.EMPTY);
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            return result;
        }
        BlockState self = level.getBlockState(terminal);
        if (!self.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return result;
        }
        Direction facing = self.getValue(BlockStateProperties.HORIZONTAL_FACING);
        MinerLayout.Front front = MinerStructure.toFront(facing);
        int[] coreOff = MinerLayout.coreFromTerminal(front);
        BlockPos core = terminal.offset(coreOff[0], coreOff[1], coreOff[2]);
        for (MinerPorts.Face face : MinerPorts.Face.VALUES) {
            BlockPos port = face.owner(core, front);
            Direction outside = face.outward(front);
            result[face.ordinal()] = NeighborIcon.of(level, port.relative(outside), outside.getOpposite());
        }
        return result;
    }

    private final class PortButton extends Widget<PortButton> {
        private final MinerPorts.Face face;

        PortButton(MinerPorts.Face face) {
            super(SIDE, SIDE);
            this.face = face;
            tooltip(this::buildTooltip);
        }

        @Override
        protected boolean focusable() {
            return false;
        }

        private boolean isNode() {
            CompoundTag d = screen.data();
            //? if >=26.1 {
            int mask = isItems() ? d.getIntOr("node_item_faces", 0) : d.getIntOr("node_energy_faces", 0);
            //?} else {
            /*int mask = isItems() ? d.getInt("node_item_faces") : d.getInt("node_energy_faces");
            *///?}
            return (mask & face.bit()) != 0;
        }

        @Override
        protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
            CompoundTag d = screen.data();
            MinerPorts ports = ports();
            boolean items = isItems();
            //? if >=26.1 {
            int connected = d.getIntOr("energy_connected", 0);
            //?} else {
            /*int connected = d.getInt("energy_connected");
            *///?}
            boolean node = isNode();
            boolean output = ports.isOutput(face);
            boolean matter = ports.isMatter(face);

            Integer color;
            if (items) {
                color = output ? Integer.valueOf(OUTPUT_COLOR) : matter ? Integer.valueOf(MATTER_COLOR) : null;
            } else if (node) {
                color = ENERGY_COLOR;
            } else if (ports.energyManual()) {
                color = ports.acceptsEnergy(face) ? Integer.valueOf(ENERGY_COLOR) : null;
            } else {
                color = (connected & face.bit()) != 0 ? Integer.valueOf(ENERGY_COLOR) : Integer.valueOf(0x7FA9B4);
            }

            style.button(c, x, y, SIDE, SIDE, state);
            if (color != null) {
                c.fill(x + 2, y + 2, x + SIDE - 2, y + SIDE - 2, 0xFF000000 | color);
                if (items && output && matter) {
                    c.fill(x + SIDE / 2, y + 2, x + SIDE - 2, y + SIDE - 2, 0xC0000000 | MATTER_COLOR);
                }
                if (state.showsHover()) {
                    c.fill(x + 2, y + 2, x + SIDE - 2, y + SIDE - 2, 0x33FFFFFF);
                }
            }
            ItemStack item = neighbor(face);
            if (!item.isEmpty()) {
                c.item(item, x + 2, y + 2);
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
            if (isNode()) {
                return false;
            }
            int base = isItems()
                    ? MinerControllerBlockEntity.BUTTON_PORT_ITEMS + face.ordinal() * 2
                    : MinerControllerBlockEntity.BUTTON_PORT_ENERGY + face.ordinal();
            MachineScreen.clickSound();
            screen.sendButton(button == InputConstants.MOUSE_BUTTON_RIGHT && isItems() ? base + 1 : base);
            return true;
        }

        private List<Component> buildTooltip() {
            CompoundTag d = screen.data();
            MinerPorts ports = ports();
            boolean items = isItems();
            boolean node = isNode();
            //? if >=26.1 {
            boolean cable = items && (d.getIntOr("cable_faces", 0) & face.bit()) != 0;
            boolean stabilized = "STABILIZED".equals(d.getStringOr("core", ""));
            //?} else {
            /*boolean cable = items && (d.getInt("cable_faces") & face.bit()) != 0;
            boolean stabilized = "STABILIZED".equals(d.getString("core"));
            *///?}
            boolean output = ports.isOutput(face);
            boolean matter = ports.isMatter(face);
            ItemStack item = neighbor(face);
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.face." + face.key()));
            if (node) {
                String role = !items ? "energy_on" : output && matter ? "both" : output ? "output" : "matter";
                lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port." + role));
                String by = cable ? "cable" : "node";
                lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port." + by).withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port." + by + "_note").withStyle(ChatFormatting.GRAY));
                return lines;
            }
            if (items) {
                String role = output && matter ? "both" : output ? "output" : matter ? "matter" : "none";
                lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port." + role));
                if (!stabilized) {
                    lines.add(Component.translatable("gui.dimensionalfluxminer.miner.port.matter_locked").withStyle(ChatFormatting.GRAY));
                }
            } else {
                lines.add(Component.translatable(ports.energyManual()
                        ? ports.acceptsEnergy(face) ? "gui.dimensionalfluxminer.miner.port.energy_on" : "gui.dimensionalfluxminer.miner.port.energy_off"
                        : "gui.dimensionalfluxminer.miner.port.energy_auto"));
            }
            if (!item.isEmpty()) {
                lines.add(item.getHoverName());
            }
            lines.add(Component.translatable(items ? "gui.dimensionalfluxminer.side_click" : "gui.dimensionalfluxminer.miner.port.energy_click")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return lines;
        }
    }
}
