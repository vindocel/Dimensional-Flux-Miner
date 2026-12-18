package dimensionalfluxminer.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dimensionalfluxminer.DfmConfig;
import dimensionalfluxminer.client.render.FluidColors;
//? if >=26.1 {
import dimensionalfluxminer.client.render.FluidSprites;
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
*///?}
import dimensionalfluxminer.compat.RecipeViewers;
import dimensionalfluxminer.machine.side.SideRoute;
import dimensionalfluxminer.machine.side.SideRules;
import dimensionalfluxminer.machine.side.Transmission;
import dimensionalfluxminer.tank.DimensionalTankBlockEntity;
import dimensionalfluxminer.tank.TankCode;
import dimensionalfluxminer.tank.TankKind;
import dimensionalfluxminer.tank.TankMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
//? if >=26.1 {
import net.minecraft.util.Util;
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.screen.ScreenBuilder;
import steelframe.api.screen.Window;
import steelframe.api.style.Style;
import steelframe.api.widget.Button;
import steelframe.api.widget.FluidGauge;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetState;

/**
 * Dimensional Tank: one reservoir (single/creative) or two (dual: B left, A right) drawn with Steelframe
 * {@link FluidGauge}, glass info display, three-color code row, channel lock button and Code Window.
 */
public class TankScreen extends MachineScreen<TankMenu> {
    private static final int RESERVOIR_W = 30;
    private static final int RESERVOIR_H = 66;
    private static final int LETTER = 0xFFE8EDEB;
    private static final int RESERVOIR_Y = 18;
    private static final int SWATCH = 12;
    private static final int INFO_H = 50;
    private static final int LIQUID = 7;
    private static final long CONFIRM_MS = 3000;

    private TankKind kind;
    private SideConfigWindow sideWindow;
    private Window codeWindow;

    public TankScreen(TankMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, TankMenu.INVENTORY_TOP + 82);
    }

    private void ensureWindows() {
        if (sideWindow != null) {
            return;
        }
        this.kind = menu.kind();
        List<Component> help = List.of(Component.translatable("gui.dimensionalfluxminer.tank.auto.help"));
        this.sideWindow = new SideConfigWindow(this, "tank.side_config", kind == TankKind.DUAL ? SideRules.TANK_DUAL
                : kind == TankKind.SINGLE ? SideRules.TANK_CONTAINERS : SideRules.TANK_SINGLE,
                kind == TankKind.SINGLE ? List.of(Transmission.ITEM, Transmission.FLUID) : List.of(Transmission.FLUID),
                menu.pos(), Map.of(
                        Transmission.FLUID, new SideConfigWindow.AutomationTab(SideConfigWindow.Automation.FLUID, help),
                        Transmission.ITEM, new SideConfigWindow.AutomationTab(SideConfigWindow.Automation.ITEMS,
                                List.of(Component.translatable("gui.dimensionalfluxminer.tank.containers.help")))));
        this.codeWindow = buildCodeWindow();
    }

    @Override
    protected void buildMachine(ScreenBuilder screen) {
        ensureWindows();
        screen.tab(MachineTabs.sideConfig(sideWindow.window()))
                .tab(themeTab());

        screen.home(panel -> {
            int infoX = kind == TankKind.DUAL ? 42 : (kind == TankKind.SINGLE ? 44 : 46);
            int infoW = kind == TankKind.DUAL ? 92 : (kind == TankKind.SINGLE ? 100 : 122);
            int infoH = kind.creative() ? 46 : INFO_H;

            panel.paint(c -> {
                if (channelLocked()) {
                    closeWindow("tank.code");
                }
                c.panelText(playerInventoryTitle.getString(), 8, TankMenu.INVENTORY_TOP - 11, c.theme().text());

                FluidStack[] chambers = chambers();
                c.steelframeGlass(infoX, RESERVOIR_Y, infoW, infoH);
                if (kind == TankKind.DUAL) {
                    c.fill(infoX + 4, RESERVOIR_Y + INFO_H / 2, infoX + infoW - 4, RESERVOIR_Y + INFO_H / 2 + 1, 0x30FFFFFF);
                    int[] order = {1, 0};
                    for (int k = 0; k < order.length; k++) {
                        int i = order[k];
                        int rowY = RESERVOIR_Y + 5 + k * 23;
                        drawLiquidLine(c, Component.translatable("gui.dimensionalfluxminer.tank.chamber_short",
                                chamberLetter(i), fluidName(chambers[i])), chambers[i], infoX + 4, rowY, infoW - 8);
                        c.displayText(amountLine(chambers[i]).getString(), infoX + 4, rowY + 10, infoW - 8);
                    }
                } else {
                    drawLiquidLine(c, fluidName(chambers[0]), chambers[0], infoX + 4, RESERVOIR_Y + 6, infoW - 8);
                    Component second = kind.creative()
                            ? Component.translatable(chambers[0].isEmpty() ? "gui.dimensionalfluxminer.creative_tank.void"
                                    : "gui.dimensionalfluxminer.creative_tank.endless")
                            : Component.translatable("gui.dimensionalfluxminer.tank.percent", percent(chambers[0]));
                    c.displayText(amountLine(chambers[0]).getString(), infoX + 4, RESERVOIR_Y + 20, infoW - 8);
                    c.displayText(second.getString(), infoX + 4, RESERVOIR_Y + 32, infoW - 8);
                    if (kind == TankKind.SINGLE) {
                        c.centeredPanelText("\u2193", TankMenu.CONTAINER_X, 44, 16, c.theme().textMuted());
                    }
                }

                if (kind.creative()) {
                    int rowY = RESERVOIR_Y + RESERVOIR_H - 16;
                    int buttonW = 46;
                    int buttonX = infoX + infoW - buttonW;
                    c.scrollingPanelText(Component.translatable("gui.dimensionalfluxminer.creative_tank.no_channels").getString(),
                            infoX, rowY + 4, buttonX - infoX - 4, c.theme().textMuted());
                } else {
                    int codeY = RESERVOIR_Y + RESERVOIR_H - SWATCH;
                    int lockX = channelLockX();
                    int codeX = lockX - 3 - (3 * SWATCH + 2 * 3);
                    Component codeLabel = Component.translatable("gui.dimensionalfluxminer.tank.code_short");
                    int labelWidth = Math.min(c.font().width(codeLabel), codeX - infoX - 3);
                    c.scrollingPanelText(codeLabel.getString(), codeX - labelWidth - 2, codeY + 2, labelWidth, c.theme().textMuted());
                    TankCode code = code();
                    boolean locked = channelLocked();
                    for (int p = 0; p < TankCode.POSITIONS; p++) {
                        int sx = codeX + p * (SWATCH + 3);
                        drawSwatch(c, sx, codeY, SWATCH, code.get(p), false);
                        if (locked) {
                            c.fill(sx + 1, codeY + 1, sx + SWATCH - 1, codeY + SWATCH - 1, 0xA0808080);
                        }
                    }
                }
            });

            if (kind == TankKind.DUAL) {
                panel.add(new ReservoirWidget(8, RESERVOIR_Y, 1), 8, RESERVOIR_Y);
                panel.add(new ReservoirWidget(138, RESERVOIR_Y, 0), 138, RESERVOIR_Y);
            } else {
                panel.add(new ReservoirWidget(8, RESERVOIR_Y, 0), 8, RESERVOIR_Y);
            }

            if (kind == TankKind.SINGLE) {
                panel.add(recipeRegion(TankMenu.CONTAINER_X - 1, 42, 18, 12,
                        //? if >=26.1 {
                        () -> new Identifier[]{RecipeViewers.TANK_CONTAINER},
                        //?} else {
                        /*() -> new ResourceLocation[]{RecipeViewers.TANK_CONTAINER},
                        *///?}
                        () -> List.of(Component.translatable("emi.category.dimensionalfluxminer.tank_container"))),
                        TankMenu.CONTAINER_X - 1, 42);
            }

            if (kind.creative()) {
                int rowY = RESERVOIR_Y + RESERVOIR_H - 16;
                int buttonW = 46;
                int buttonX = infoX + infoW - buttonW;
                Component label = Component.translatable("gui.dimensionalfluxminer.creative_tank.clear");
                panel.add(Button.text(label, () -> sendButton(DimensionalTankBlockEntity.BUTTON_CLEAR))
                        .disabledWhen(() -> chambers()[0].isEmpty(), Component.empty())
                        .size(buttonW, 16)
                        .tooltip(() -> List.of(label,
                                Component.translatable("gui.dimensionalfluxminer.creative_tank.clear.help")
                                        .withStyle(ChatFormatting.GRAY))), buttonX, rowY);
            } else {
                int codeY = RESERVOIR_Y + RESERVOIR_H - SWATCH;
                int lockX = channelLockX();
                int codeX = lockX - 3 - (3 * SWATCH + 2 * 3);
                panel.add(new RegionWidget(codeX, codeY, 3 * SWATCH + 6, SWATCH)
                        .visibleWhen(() -> !channelLocked())
                        .onClick(() -> openWindow(codeWindow))
                        .tooltip(() -> codeTooltip(code())), codeX, codeY);

                panel.add(Button.icon(Icons.LOCK_OPEN, () -> {
                            if (shiftHeld()) {
                                sendButton(DimensionalTankBlockEntity.BUTTON_CHANNEL_LOCK);
                            }
                        })
                        .activeIcon(Icons.LOCK)
                        .activeWhen(this::channelLocked)
                        .size(14, 14)
                        .tooltip(() -> List.of(
                                channelLocked() ? Component.translatable("gui.dimensionalfluxminer.tank.channel_locked")
                                        : Component.translatable("gui.dimensionalfluxminer.tank.channel_open", codeText(code())),
                                Component.translatable("gui.dimensionalfluxminer.tank.channel_mode_help")
                                        .withStyle(ChatFormatting.GRAY))), lockX, codeY - 1);
            }
        });
    }

    @Override
    protected void paintUnderSlots(Canvas c) {
        if (kind != TankKind.SINGLE) {
            return;
        }
        for (int slot = 0; slot < 2; slot++) {
            int left = leftPos + TankMenu.CONTAINER_X - 1;
            int top = topPos + (slot == 0 ? TankMenu.DRAIN_Y : TankMenu.FILL_Y) - 1;
            int color = slot == 0 ? SideRoute.CONTAINER_DRAIN_BOTH.color() : SideRoute.CONTAINER_FILL_BOTH.color();
            c.fill(left, top - 2, left + 18, top, color);
            if (isWindowOpen(sideWindow.window().key()) && sideWindow.focusedRoute().containerSlot() == slot) {
                c.fill(left + 1, top + 1, left + 17, top + 17, (color & 0xFFFFFF) | 0x66000000);
            }
        }
    }

    @Override
    protected List<Component> emptySlotTooltip(Slot slot) {
        if (kind == TankKind.SINGLE) {
            if (slot == menu.getSlot(0)) {
                return List.of(Component.translatable("gui.dimensionalfluxminer.tank.container_drain"));
            }
            if (slot == menu.getSlot(1)) {
                return List.of(Component.translatable("gui.dimensionalfluxminer.tank.container_fill"));
            }
        }
        return List.of();
    }

    private Window buildCodeWindow() {
        final int field = 18;
        final int cell = 16;
        final int winW = 156;
        final int winH = 128; // 144 outer
        final int[] selected = {0};
        final int[] armed = {-1};
        final long[] armedAt = {0L};

        Window w = Window.of("tank.code", Component.translatable("gui.dimensionalfluxminer.tank.code"), winW, winH)
                .onClose(() -> {
                    selected[0] = 0;
                    armed[0] = -1;
                });

        w.content(panel -> {
            panel.paint(c -> {
                int width = panel.width();
                if (armed[0] >= 0 && Util.getMillis() - armedAt[0] > CONFIRM_MS) {
                    armed[0] = -1;
                }
                TankCode code = code();
                int fieldsX = (width - (3 * field + 2 * 8)) / 2;
                for (int p = 0; p < TankCode.POSITIONS; p++) {
                    int fx = fieldsX + p * (field + 8);
                    drawSwatch(c, fx, 6, field, code.get(p), p == selected[0]);
                    String num = Integer.toString(p + 1);
                    c.centeredPanelText(num, fx, 6 + field + 2, field,
                            p == selected[0] ? c.theme().text() : c.theme().textMuted());
                }
                Component note = Component.translatable("gui.dimensionalfluxminer.tank.code.kind_note");
                fittedPanelText(c, note, 4, winH - 12, width - 8, c.theme().textMuted());
            });

            int fieldsX = (winW - (3 * field + 2 * 8)) / 2;
            for (int p = 0; p < TankCode.POSITIONS; p++) {
                int position = p;
                int fx = fieldsX + p * (field + 8);
                panel.add(new RegionWidget(fx, 6, field, field)
                        .onClick(() -> selected[0] = position)
                        .tooltip(() -> List.of(
                                Component.translatable("gui.dimensionalfluxminer.tank.code.position",
                                        position + 1, colorName(code().get(position))),
                                Component.translatable("gui.dimensionalfluxminer.tank.code.select")
                                        .withStyle(ChatFormatting.DARK_GRAY))), fx, 6);
            }

            int paletteX = (winW - 8 * (cell + 2) + 2) / 2;
            int paletteY = 40;
            for (DyeColor color : DyeColor.values()) {
                int cx = paletteX + (color.getId() % 8) * (cell + 2);
                int cy = paletteY + (color.getId() / 8) * (cell + 2);
                panel.add(new RegionWidget(cx, cy, cell, cell)
                        .paintWith((c, x, y, width, height, state) -> {
                            drawSwatch(c, x, y, cell, color, false);
                            if (state.showsHover()) {
                                c.fill(x + 1, y + 1, x + cell - 1, y + cell - 1, 0x40FFFFFF);
                            }
                        })
                        .onClick(() -> {
                            int id = DimensionalTankBlockEntity.BUTTON_CODE_BASE + selected[0] * 16 + color.getId();
                            selected[0] = (selected[0] + 1) % TankCode.POSITIONS;
                            sendButton(id);
                        })
                        .tooltip(() -> List.of(colorName(color),
                                Component.translatable("gui.dimensionalfluxminer.tank.code.apply", selected[0] + 1)
                                        .withStyle(ChatFormatting.DARK_GRAY))), cx, cy);
            }

            panel.add(Button.text(() -> code().personal()
                            ? Component.translatable("gui.dimensionalfluxminer.tank.personal.owner", code().ownerName().orElse("?"))
                            : Component.translatable("gui.dimensionalfluxminer.tank.public"),
                            () -> sendButton(DimensionalTankBlockEntity.BUTTON_PERSONAL))
                    .disabledWhen(() -> !code().personal() && !menu.getCarried().is(DfmConfig.tankPersonalItem()), Component.empty())
                    .size(winW - 12, 14)
                    .tooltip(() -> {
                        TankCode code = code();
                        boolean personal = code.personal();
                        ItemStack itemNameStack = new ItemStack(DfmConfig.tankPersonalItem());
                        Component label = personal
                                ? Component.translatable("gui.dimensionalfluxminer.tank.personal.owner", code.ownerName().orElse("?"))
                                : Component.translatable("gui.dimensionalfluxminer.tank.public");
                        return List.of(
                                label,
                                Component.translatable(personal ? "gui.dimensionalfluxminer.tank.personal.help"
                                        : "gui.dimensionalfluxminer.tank.public.help").withStyle(ChatFormatting.GRAY),
                                Component.translatable(personal ? "gui.dimensionalfluxminer.tank.personal.remove"
                                        : "gui.dimensionalfluxminer.tank.public.make", itemNameStack.getHoverName())
                                        .withStyle(ChatFormatting.DARK_GRAY));
                    }), 6, 78);

            int[] order = kind == TankKind.DUAL ? new int[]{1, 0} : new int[]{0};
            int gap = 4;
            int buttonW = (winW - 12 - gap * (order.length - 1)) / order.length;
            for (int k = 0; k < order.length; k++) {
                int chamber = order[k];
                panel.add(Button.text(() -> armed[0] == chamber
                                ? Component.translatable("gui.dimensionalfluxminer.tank.clear.confirm")
                                : kind == TankKind.DUAL
                                ? Component.translatable("gui.dimensionalfluxminer.tank.clear.chamber", chamberLetter(chamber))
                                : Component.translatable("gui.dimensionalfluxminer.creative_tank.clear"),
                                () -> {
                                    if (armed[0] == chamber && Util.getMillis() - armedAt[0] <= CONFIRM_MS) {
                                        armed[0] = -1;
                                        sendButton(DimensionalTankBlockEntity.BUTTON_CLEAR + chamber);
                                    } else {
                                        armed[0] = chamber;
                                        armedAt[0] = Util.getMillis();
                                    }
                                })
                        .disabledWhen(() -> chambers()[chamber].isEmpty(), Component.empty())
                        .size(buttonW, 14)
                        .tooltip(() -> List.of(
                                kind == TankKind.DUAL
                                        ? Component.translatable("gui.dimensionalfluxminer.tank.clear.chamber", chamberLetter(chamber))
                                        : Component.translatable("gui.dimensionalfluxminer.creative_tank.clear"),
                                Component.translatable("gui.dimensionalfluxminer.tank.clear.help").withStyle(ChatFormatting.GRAY),
                                Component.translatable("gui.dimensionalfluxminer.tank.clear.twice").withStyle(ChatFormatting.DARK_GRAY))),
                        6 + k * (buttonW + gap), 96);
            }
        });
        return w;
    }

    private final class ReservoirWidget extends Widget<ReservoirWidget> {
        private final int chamber;

        ReservoirWidget(int x, int y, int chamber) {
            super(RESERVOIR_W, RESERVOIR_H);
            at(x, y);
            this.chamber = chamber;
            tooltip(this::buildTooltip);
        }

        @Override
        protected boolean focusable() {
            return false;
        }

        @Override
        protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
            FluidStack stack = chambers()[chamber];
            int cap = kind.creative() ? Math.max(1, stack.getAmount()) : capacity();
            int gx = x + (RESERVOIR_W - FluidGauge.MAX_WIDTH) / 2;
            int gy = y + (RESERVOIR_H - FluidGauge.HEIGHT) / 2;
            FluidGauge.draw(c, gx, gy, RESERVOIR_W, stack, cap);
            if (isWindowOpen(sideWindow.window().key()) && sideWindow.focusedRoute().fluidChamber() == chamber) {
                c.frame(gx - 1, gy - 1, FluidGauge.MAX_WIDTH + 2, FluidGauge.HEIGHT + 2, sideWindow.focusedRoute().color());
            }
            if (kind == TankKind.DUAL) {
                c.shadowedText(chamberLetter(chamber), x + 5, y + 5, LETTER);
            }
            if (state.showsHover() && !menu.getCarried().isEmpty()) {
                c.fill(gx + 3, gy + 3, gx + FluidGauge.MAX_WIDTH - 3, gy + FluidGauge.HEIGHT - 3, 0x30FFFFFF);
            }
        }

        @Override
        protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
            if (button == InputConstants.MOUSE_BUTTON_LEFT && !menu.getCarried().isEmpty()) {
                clickSound();
                sendButton(DimensionalTankBlockEntity.BUTTON_CONTAINER + chamber);
                return true;
            }
            return false;
        }

        private List<Component> buildTooltip() {
            FluidStack stack = chambers()[chamber];
            List<Component> lines = new ArrayList<>();
            if (kind == TankKind.DUAL) {
                lines.add(Component.translatable("gui.dimensionalfluxminer.tank.chamber", chamberLetter(chamber)));
            }
            lines.add(fluidName(stack));
            lines.add(kind.creative()
                    ? amountLine(stack).copy().withStyle(ChatFormatting.GRAY)
                    : Component.translatable("gui.dimensionalfluxminer.tank.amount_exact",
                            String.format(Locale.ROOT, "%,d", stack.getAmount()),
                            String.format(Locale.ROOT, "%,d", capacity())).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("gui.dimensionalfluxminer.tank.container_hint")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return lines;
        }
    }

    private TankCode code() {
        //? if >=26.1 {
        return TankCode.load(data().getCompoundOrEmpty("code"));
        //?} else {
        /*return TankCode.load(data().getCompound("code"));
        *///?}
    }

    private boolean channelLocked() {
        //? if >=26.1 {
        return data().getBooleanOr("channel_locked", false);
        //?} else {
        /*return data().getBoolean("channel_locked");
        *///?}
    }

    private FluidStack[] chambers() {
        //? if >=26.1 {
        return DimensionalTankBlockEntity.readChambers(data().getListOrEmpty("chambers"), kind.chambers(),
        //?} else {
        /*return DimensionalTankBlockEntity.readChambers(data().getList("chambers", Tag.TAG_COMPOUND), kind.chambers(),
        *///?}
                menu.player().registryAccess());
    }

    private int capacity() {
        //? if >=26.1 {
        return Math.max(1, data().getIntOr("capacity", 0));
        //?} else {
        /*return Math.max(1, data().getInt("capacity"));
        *///?}
    }

    private int channelLockX() {
        return kind == TankKind.DUAL ? 120 : 130;
    }

    private static void drawSwatch(Canvas c, int x, int y, int size, DyeColor color, boolean selected) {
        c.slot(x, y, size, size);
        c.fill(x + 1, y + 1, x + size - 1, y + size - 1, 0xFF000000 | (color.getTextureDiffuseColor() & 0xFFFFFF));
        if (selected) {
            c.frame(x - 1, y - 1, size + 2, size + 2, c.theme().accent().displayText());
        }
    }

    private static void drawLiquidLine(Canvas c, Component text, FluidStack stack, int x, int y, int maxWidth) {
        int color = liquidColor(stack);
        c.fill(x, y, x + LIQUID, y + LIQUID, 0xFF1A2026);
        c.fill(x + 1, y + 1, x + LIQUID - 1, y + LIQUID - 1, color < 0 ? 0xFF2B343D : (0xFF000000 | color));
        c.displayText(text.getString(), x + LIQUID + 3, y, maxWidth - LIQUID - 3);
    }

    private static int liquidColor(FluidStack stack) {
        if (stack.isEmpty()) {
            return -1;
        }
        //? if >=26.1 {
        return FluidColors.color(FluidSprites.still(stack.getFluid()), FluidSprites.tint(stack)) & 0xFFFFFF;
        //?} else {
        /*IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(stack.getFluid());
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(stack));
        return FluidColors.color(sprite, ext.getTintColor(stack)) & 0xFFFFFF;
        *///?}
    }

    private static void fittedPanelText(Canvas c, Component text, int x, int y, int maxWidth, int argb) {
        String s = text.getString();
        int w = c.font().width(s);
        if (w <= maxWidth) {
            c.centeredPanelText(s, x, y, maxWidth, argb);
            return;
        }
        float scale = Math.max(0.5F, (float) maxWidth / w);
        float cx = x + maxWidth / 2.0F;
        float scaledX = -w / 2.0F;
        //? if >=26.1 {
        c.graphics().pose().pushMatrix();
        c.graphics().pose().translate(cx, y + 4.0F);
        c.graphics().pose().scale(scale, scale);
        c.panelText(s, Math.round(scaledX), -4, argb);
        c.graphics().pose().popMatrix();
        //?} else {
        /*c.graphics().pose().pushPose();
        c.graphics().pose().translate(cx, y + 4.0F, 0.0F);
        c.graphics().pose().scale(scale, scale, 1.0F);
        c.panelText(s, Math.round(scaledX), -4, argb);
        c.graphics().pose().popPose();
        *///?}
    }

    private static String chamberLetter(int chamber) {
        return chamber == 0 ? "A" : "B";
    }

    private static Component fluidName(FluidStack stack) {
        return stack.isEmpty() ? Component.translatable("gui.dimensionalfluxminer.tank.empty") : stack.getHoverName();
    }

    private Component amountLine(FluidStack stack) {
        if (kind.creative()) {
            return Component.translatable(stack.isEmpty() ? "gui.dimensionalfluxminer.tank.empty"
                    : "gui.dimensionalfluxminer.creative_tank.infinite");
        }
        return Component.translatable("gui.dimensionalfluxminer.tank.amount",
                MachineText.compact(stack.getAmount()), MachineText.compact(capacity()));
    }

    private String percent(FluidStack stack) {
        double p = stack.getAmount() * 100.0 / capacity();
        if (p == 0 || p >= 10) {
            return String.format(Locale.ROOT, "%.0f", p);
        }
        return String.format(Locale.ROOT, "%.1f", p);
    }

    private static List<Component> codeTooltip(TankCode code) {
        return List.of(
                Component.translatable("gui.dimensionalfluxminer.tank.code_value", codeText(code)),
                Component.translatable(code.personal() ? "gui.dimensionalfluxminer.tank.personal.owner" : "gui.dimensionalfluxminer.tank.public",
                        code.ownerName().orElse("?")),
                Component.translatable("gui.dimensionalfluxminer.tank.code.click").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component codeText(TankCode code) {
        return Component.literal("")
                .append(colorName(code.get(0))).append(Component.literal(" · "))
                .append(colorName(code.get(1))).append(Component.literal(" · "))
                .append(colorName(code.get(2)));
    }

    private static Component colorName(DyeColor color) {
        return Component.translatable("color.minecraft." + color.getName());
    }
}
