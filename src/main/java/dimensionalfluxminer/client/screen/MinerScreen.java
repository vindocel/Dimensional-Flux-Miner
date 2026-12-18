package dimensionalfluxminer.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dimensionalfluxminer.machine.RedstoneMode;
import dimensionalfluxminer.miner.MatterValues;
import dimensionalfluxminer.miner.MinerControllerBlockEntity;
import dimensionalfluxminer.miner.MinerMenu;
import dimensionalfluxminer.miner.MinerStatus;
import dimensionalfluxminer.registry.DfmItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
//? if >=26.1 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import steelframe.api.bind.Bind;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.screen.ScreenBuilder;
import steelframe.api.screen.Window;
import steelframe.api.style.Style;
import steelframe.api.widget.Button;
import steelframe.api.widget.EnergyGauge;
import steelframe.api.widget.Field;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetState;

/**
 * Dimensional Flux Miner terminal: glass status screen with LED, horizontal energy bar, power/filter buttons, Core
 * slot, 27 output slots, and floating Filter / Side Configuration / Details / Upgrades windows.
 */
public class MinerScreen extends MachineScreen<MinerMenu> {
    private static final int TERMINAL_X = 38;
    private static final int TERMINAL_Y = 18;
    private static final int TERMINAL_W = 104;
    private static final int TERMINAL_H = 55;
    private static final int ENERGY_Y = TERMINAL_Y + TERMINAL_H + 2;
    private static final int LAMP_RUNNING = 0xFF5BE37A;
    private static final int LAMP_STOPPED = 0xFFFF8A2E;
    private static final int BUTTONS_X = 12;
    private static final int BUTTON_SIZE = 18;
    private static final int BUTTON_STEP = BUTTON_SIZE + 2;

    private Window filterWindow;
    private MinerSideWindow sideWindow;
    private Window detailsWindow;
    private Window upgradeWindow;

    public MinerScreen(MinerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 242);
    }

    private void ensureWindows() {
        if (sideWindow != null) {
            return;
        }
        detailsWindow = MachineWindows.info("miner.details",
                Component.translatable("gui.dimensionalfluxminer.miner.details"), this::details);
        upgradeWindow = MachineWindows.upgrade("miner.upgrades", menu.upgradeSlot());
        sideWindow = new MinerSideWindow(this, menu.pos());
        filterWindow = buildFilterWindow();
    }

    @Override
    protected void buildMachine(ScreenBuilder screen) {
        ensureWindows();
        screen.tab(MachineTabs.sideConfig(sideWindow.window())
                        .disabledWhen(menu::locked, () -> Component.translatable("gui.dimensionalfluxminer.miner.locked")))
                .tab(MachineTabs.detailsLeft(detailsWindow))
                .tab(themeTab())
                .tab(MachineTabs.warnings(this::problems))
                .tab(MachineTabs.upgrades(upgradeWindow)
                        .disabledWhen(menu::locked, () -> Component.translatable("gui.dimensionalfluxminer.miner.locked")))
                .tab(MachineTabs.rate(this, MinerControllerBlockEntity.BUTTON_RATE_CYCLE,
                        MinerControllerBlockEntity.BUTTON_RATE_CYCLE_BACK, () -> {
                            CompoundTag d = data();
                            //? if >=26.1 {
                            return List.of(
                                    Component.translatable("gui.dimensionalfluxminer.rate.consumption", MachineText.fe(d.getLongOr("power", 0L))),
                                    Component.translatable("gui.dimensionalfluxminer.miner.max_throughput", MachineText.number(d.getDoubleOr("nominal", 0.0))));
                            //?} else {
                            /*return List.of(
                                    Component.translatable("gui.dimensionalfluxminer.rate.consumption", MachineText.fe(d.getLong("power"))),
                                    Component.translatable("gui.dimensionalfluxminer.miner.max_throughput", MachineText.number(d.getDouble("nominal"))));
                            *///?}
                        }).disabledWhen(menu::locked, () -> Component.translatable("gui.dimensionalfluxminer.miner.locked")))
                .tab(MachineTabs.redstone(this, MinerControllerBlockEntity.BUTTON_REDSTONE, MinerControllerBlockEntity.BUTTON_REDSTONE,
                        () -> redstoneMode(data()), () -> minerStatus(data()) == MinerStatus.REDSTONE_HALT)
                        .disabledWhen(menu::locked, () -> Component.translatable("gui.dimensionalfluxminer.miner.locked")));

        screen.home(panel -> {
            panel.paint(c -> {
                if (menu.locked()) {
                    closeLockedWindows();
                }
                c.panelText(playerInventoryTitle.getString(), 8, MinerMenu.INVENTORY_TOP - 11, c.theme().text());

                CompoundTag d = data();
                c.steelframeGlass(TERMINAL_X, TERMINAL_Y, TERMINAL_W, TERMINAL_H);
                List<Component> lines = screenText(d);
                drawTerminalLine(c, lines.get(0), TERMINAL_X + 4, TERMINAL_Y + 5, TERMINAL_W - 8 - 8);
                for (int i = 1; i < lines.size(); i++) {
                    drawTerminalLine(c, lines.get(i), TERMINAL_X + 4, TERMINAL_Y + 17 + (i - 1) * 12, TERMINAL_W - 8);
                }
                drawStatusLamp(c, d, TERMINAL_X + TERMINAL_W - 8, TERMINAL_Y + 6);
            });

            panel.add(new RegionWidget(TERMINAL_X, TERMINAL_Y, TERMINAL_W, TERMINAL_H)
                    .tooltip(() -> metrics(data())), TERMINAL_X, TERMINAL_Y);

            panel.add(EnergyGauge.horizontal(() -> {
                        CompoundTag d = data();
                        //? if >=26.1 {
                        return EnergyGauge.fraction(d.getLongOr("fe", 0L), Math.max(1, d.getLongOr("fe_capacity", 0L)));
                        //?} else {
                        /*return EnergyGauge.fraction(d.getLong("fe"), Math.max(1, d.getLong("fe_capacity")));
                        *///?}
                    })
                    .inAccent()
                    .width(TERMINAL_W)
                    .tooltip(() -> MachineText.energyTooltip(data())), TERMINAL_X, ENERGY_Y);

            panel.add(Button.icon(Icons.POWER_ON, () -> {
                        if (!menu.locked()) {
                            sendButton(MinerControllerBlockEntity.BUTTON_RUN);
                        }
                    })
                    .iconWhen(() -> isRunning() ? Icons.POWER_OFF : Icons.POWER_ON)
                    .activeWhen(this::isRunning)
                    .disabledWhen(menu::locked, () -> Component.translatable("gui.dimensionalfluxminer.miner.locked"))
                    .size(BUTTON_SIZE, BUTTON_SIZE)
                    .tooltip(() -> menu.locked() ? lockedTooltip() : List.of(
                            Component.translatable(isRunning() ? "gui.dimensionalfluxminer.miner.power.on"
                                    : "gui.dimensionalfluxminer.miner.power.off"),
                            Component.translatable("gui.dimensionalfluxminer.miner.run.tooltip").withStyle(ChatFormatting.GRAY))),
                    BUTTONS_X, TERMINAL_Y);

            panel.add(Button.icon(Icons.FILTER, () -> {
                        if (!menu.locked()) {
                            openWindow(filterWindow);
                        }
                    })
                    .activeWhen(() -> selectedCount(data()) > 0)
                    .disabledWhen(menu::locked, () -> Component.translatable("gui.dimensionalfluxminer.miner.locked"))
                    .size(BUTTON_SIZE, BUTTON_SIZE)
                    .tooltip(() -> {
                        if (menu.locked()) {
                            return lockedTooltip();
                        }
                        int selected = selectedCount(data());
                        return List.of(
                                Component.translatable(selected == 0 ? "gui.dimensionalfluxminer.miner.filter.off"
                                        : "gui.dimensionalfluxminer.miner.filter.on", selected),
                                Component.translatable("gui.dimensionalfluxminer.miner.filter.tooltip").withStyle(ChatFormatting.GRAY));
                    }), BUTTONS_X, TERMINAL_Y + BUTTON_STEP);

            // Translucent shade over the 27 output slots until a Core is inserted.
            panel.add(new RegionWidget(MinerMenu.OUTPUT_X - 1, MinerMenu.OUTPUT_Y - 1, 9 * 18, 3 * 18)
                    .visibleWhen(menu::locked)
                    .paintWith((c, x, y, w, h, state) -> c.fill(x, y, x + w, y + h, 0xA0101418))
                    .tooltip(this::lockedTooltip),
                    MinerMenu.OUTPUT_X - 1, MinerMenu.OUTPUT_Y - 1);
        });
    }

    @Override
    protected void paintUnderSlots(Canvas c) {
        if (!menu.getSlot(0).hasItem()) {
            int x = leftPos + MinerMenu.CORE_X - 1;
            int y = topPos + MinerMenu.CORE_Y - 1;
            c.frame(x, y, 18, 18, 0xFF2E6E75);
            ghost(c, new ItemStack(DfmItems.BASIC_DIMENSIONAL_CORE.get()), x + 1, y + 1);
        }
    }

    @Override
    protected List<Component> emptySlotTooltip(Slot slot) {
        if (slot == menu.getSlot(0)) {
            return List.of(Component.translatable("gui.dimensionalfluxminer.miner.core_slot"));
        }
        return List.of();
    }

    private boolean isRunning() {
        //? if >=26.1 {
        return data().getBooleanOr("run", false);
        //?} else {
        /*return data().getBoolean("run");
        *///?}
    }

    private void closeLockedWindows() {
        closeWindow("miner.filter");
        closeWindow("miner.side_config");
        closeWindow("miner.upgrades");
    }

    private static void drawTerminalLine(Canvas c, Component line, int x, int y, int width) {
        Integer explicit = line.getStyle().getColor() != null ? (0xFF000000 | line.getStyle().getColor().getValue()) : null;
        c.scrollingText(line.getString(), x, y, width, explicit != null ? explicit : c.theme().accent().displayText());
    }

    private static void drawStatusLamp(Canvas c, CompoundTag d, int x, int y) {
        //? if >=26.1 {
        String core = d.getStringOr("core", "");
        MinerStatus status = core.isEmpty() || "NONE".equals(core) ? MinerStatus.CORE_MISSING : parseStatus(d.getStringOr("status", ""));
        //?} else {
        /*String core = d.getString("core");
        MinerStatus status = core.isEmpty() || "NONE".equals(core) ? MinerStatus.CORE_MISSING : parseStatus(d.getString("status"));
        *///?}
        int color;
        long periodMs;
        switch (status) {
            case RUNNING -> {
                color = LAMP_RUNNING;
                periodMs = 0;
            }
            case MANUAL_STOP, REDSTONE_HALT -> {
                color = LAMP_STOPPED;
                periodMs = 0;
            }
            case CORE_MISSING, MULTIBLOCK_INVALID -> {
                color = MachineText.SCREEN_ERROR;
                periodMs = 400;
            }
            default -> {
                color = MachineText.SCREEN_WARN;
                periodMs = 800;
            }
        }
        boolean lit = periodMs <= 0 || ((Util.getMillis() / periodMs) % 2 == 0);
        c.fill(x, y, x + 4, y + 4, 0xFF1A2026);
        c.fill(x + 1, y + 1, x + 3, y + 3, lit ? color : 0xFF2B343D);
    }

    private List<Component> problems() {
        if (menu.locked()) {
            return List.of();
        }
        CompoundTag d = data();
        List<Component> problems = new ArrayList<>();
        switch (minerStatus(d)) {
            case REDSTONE_HALT -> problems.add(MachineTabs.redstoneProblem(redstoneMode(d)));
            case OUTPUT_BLOCKED -> problems.add(Component.translatable("gui.dimensionalfluxminer.problem.output_blocked"));
            case WAITING_FOR_ENERGY -> problems.add(Component.translatable("gui.dimensionalfluxminer.problem.no_energy"));
            default -> {
            }
        }
        return problems;
    }

    private List<Component> lockedTooltip() {
        return List.of(Component.translatable("gui.dimensionalfluxminer.miner.locked").withStyle(ChatFormatting.YELLOW));
    }

    private List<Component> screenText(CompoundTag d) {
        //? if >=26.1 {
        Component matter = Component.translatable("gui.dimensionalfluxminer.miner.dm.terminal",
                dmValue(d.getLongOr("dm", 0L)), dmValue(MatterValues.BUFFER_UNITS));
        String core = d.getStringOr("core", "");
        //?} else {
        /*Component matter = Component.translatable("gui.dimensionalfluxminer.miner.dm.terminal",
                dmValue(d.getLong("dm")), dmValue(MatterValues.BUFFER_UNITS));
        String core = d.getString("core");
        *///?}
        if (core.isEmpty() || "NONE".equals(core)) {
            return List.of(
                    Component.translatable("gui.dimensionalfluxminer.miner.system_offline").withColor(MachineText.SCREEN_ERROR & 0xFFFFFF),
                    Component.translatable("gui.dimensionalfluxminer.miner.core_required").withColor(MachineText.SCREEN_WARN & 0xFFFFFF),
                    matter);
        }
        //? if >=26.1 {
        MinerStatus status = parseStatus(d.getStringOr("status", ""));
        String limit = d.getStringOr("limit", "").isEmpty() ? "NONE" : d.getStringOr("limit", "");
        //?} else {
        /*MinerStatus status = parseStatus(d.getString("status"));
        String limit = d.getString("limit").isEmpty() ? "NONE" : d.getString("limit");
        *///?}
        int statusRgb = (status == MinerStatus.RUNNING ? theme().accent().displayText() : MachineText.SCREEN_WARN) & 0xFFFFFF;
        return List.of(
                Component.translatable(status.key()).withColor(statusRgb),
                Component.translatable("gui.dimensionalfluxminer.miner.core." + core.toLowerCase(Locale.ROOT)),
                limitLine(limit),
                matter);
    }

    private static Component limitLine(String limit) {
        MinerStatus.LimitingFactor factor;
        try {
            factor = MinerStatus.LimitingFactor.valueOf(limit);
        } catch (IllegalArgumentException e) {
            factor = MinerStatus.LimitingFactor.NONE;
        }
        Component line = Component.translatable("gui.dimensionalfluxminer.miner.limiting", Component.translatable(factor.key()));
        return factor == MinerStatus.LimitingFactor.NONE ? line : line.copy().withColor(MachineText.SCREEN_WARN & 0xFFFFFF);
    }

    private Window buildFilterWindow() {
        final int columns = 7;
        final int gridTop = 36;
        final int winW = 156;
        final String[] query = {""};

        return Window.of("miner.filter", Component.translatable("gui.dimensionalfluxminer.miner.filter.title"), winW, 90)
                .sizeWhen((sw, sh) -> {
                    int shown = visibleFamilies(familiesList(), query[0]).size();
                    int rows = Math.max(1, (shown + columns - 1) / columns);
                    return new Window.Size(winW, gridTop + rows * 20 + 24);
                })
                .onClose(() -> query[0] = "")
                .content(panel -> {
                    panel.paint(c -> {
                        int width = panel.width();
                        CompoundTag d = data();
                        c.steelframeGlass(6, 2, width - 12, 12);
                        c.displayText(Component.translatable(selectedCount(d) == 0
                                ? "gui.dimensionalfluxminer.miner.filter.state_off"
                                : "gui.dimensionalfluxminer.miner.filter.state_on").getString(), 9, 4, width - 18);

                        ListTag families = familiesList();
                        List<Integer> shown = visibleFamilies(families, query[0]);
                        if (families.isEmpty()) {
                            c.centeredPanelText(Component.translatable("gui.dimensionalfluxminer.miner.filter.empty_profile").getString(),
                                    6, gridTop + 5, width - 12, c.theme().textMuted());
                        } else if (shown.isEmpty()) {
                            c.centeredPanelText(Component.translatable("gui.dimensionalfluxminer.miner.filter.no_match").getString(),
                                    6, gridTop + 5, width - 12, c.theme().textMuted());
                        }
                    });

                    panel.add(Field.text(Bind.of(() -> query[0], v -> query[0] = v))
                            .placeholder(Component.translatable("gui.dimensionalfluxminer.miner.filter.search"))
                            .maxLength(32)
                            .size(winW - 12, 14)
                            .tooltip(() -> List.of(Component.translatable("gui.dimensionalfluxminer.miner.filter.search_tooltip")
                                    .withStyle(ChatFormatting.GRAY))), 6, 18);

                    Button clearBtn = Button.text(Component.translatable("gui.dimensionalfluxminer.miner.filter.clear"),
                                    () -> sendButton(MinerControllerBlockEntity.BUTTON_FILTER_CLEAR))
                            .disabledWhen(() -> selectedCount(data()) <= 0, Component.empty())
                            .size(winW - 12, 18);
                    panel.add(new FilterGridWidget(winW, gridTop, columns, () -> query[0], clearBtn),
                            (winW - columns * 20) / 2, gridTop);
                    panel.add(clearBtn, 6, gridTop + 22);
                });
    }

    private final class FilterGridWidget extends Widget<FilterGridWidget> {
        private final int columns;
        private final java.util.function.Supplier<String> query;
        private final Button clearButton;
        private int hoveredIndex = -1;

        FilterGridWidget(int winW, int gridTop, int columns, java.util.function.Supplier<String> query, Button clearButton) {
            super(columns * 20, 20);
            at((winW - columns * 20) / 2, gridTop);
            this.columns = columns;
            this.query = query;
            this.clearButton = clearButton;
            tooltip(this::hoveredTooltip);
        }

        @Override
        protected boolean focusable() {
            return false;
        }

        private void syncLayout(int shownCount) {
            int rows = Math.max(1, (shownCount + columns - 1) / columns);
            this.height = rows * 20;
            clearButton.at(6, y + rows * 20 + 2);
        }

        @Override
        protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
            ListTag families = familiesList();
            List<Integer> shown = visibleFamilies(families, query.get());
            syncLayout(shown.size());
            hoveredIndex = -1;
            for (int n = 0; n < shown.size(); n++) {
                int i = shown.get(n);
                //? if >=26.1 {
                CompoundTag f = families.getCompoundOrEmpty(i);
                boolean selected = f.getBooleanOr("selected", false);
                //?} else {
                /*CompoundTag f = families.getCompound(i);
                boolean selected = f.getBoolean("selected");
                *///?}
                int fx = x + (n % columns) * 20;
                int fy = y + (n / columns) * 20;
                if (selected) {
                    c.texture(OUTPUT_SLOT_TEX, fx, fy, 18, 18, 18, 18, 0xFFFFFFFF);
                } else {
                    c.slot(fx, fy, 18, 18);
                }
                c.item(icon(f), fx + 1, fy + 1);
                if (selected) {
                    c.icon(Icons.CHECK_6, fx + 11, fy + 1, 0xFF70FF9C);
                }
                if (mouseX >= fx + 1 && mouseY >= fy + 1 && mouseX < fx + 17 && mouseY < fy + 17) {
                    hoveredIndex = i;
                    c.fill(fx + 1, fy + 1, fx + 17, fy + 17, 0x80FFFFFF);
                }
            }
        }

        @Override
        protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                return false;
            }
            int col = (int) mouseX / 20;
            int row = (int) mouseY / 20;
            if (col < 0 || col >= columns || row < 0) {
                return false;
            }
            ListTag families = familiesList();
            List<Integer> shown = visibleFamilies(families, query.get());
            int n = row * columns + col;
            if (n < 0 || n >= shown.size()) {
                return false;
            }
            int index = shown.get(n);
            clickSound();
            sendButton(MinerControllerBlockEntity.BUTTON_FILTER_TOGGLE + index);
            return true;
        }

        private List<Component> hoveredTooltip() {
            if (hoveredIndex < 0) {
                return List.of();
            }
            ListTag families = familiesList();
            if (hoveredIndex >= families.size()) {
                return List.of();
            }
            //? if >=26.1 {
            CompoundTag f = families.getCompoundOrEmpty(hoveredIndex);
            boolean selected = f.getBooleanOr("selected", false);
            String key = f.getStringOr("key", "");
            int weight = f.getIntOr("weight", 0);
            //?} else {
            /*CompoundTag f = families.getCompound(hoveredIndex);
            boolean selected = f.getBoolean("selected");
            String key = f.getString("key");
            int weight = f.getInt("weight");
            *///?}
            return List.of(
                    name(f),
                    Component.literal(key).withStyle(ChatFormatting.GRAY),
                    Component.translatable("gui.dimensionalfluxminer.miner.filter.weight", weight),
                    Component.translatable(selected
                            ? "gui.dimensionalfluxminer.miner.filter.kept"
                            : "gui.dimensionalfluxminer.miner.filter.not_selected"));
        }
    }

    private ListTag familiesList() {
        //? if >=26.1 {
        return data().getListOrEmpty("families");
        //?} else {
        /*return data().getList("families", Tag.TAG_COMPOUND);
        *///?}
    }

    private static List<Integer> visibleFamilies(ListTag families, String query) {
        String q = fold(query.trim());
        List<Integer> shown = new ArrayList<>();
        for (int i = 0; i < families.size(); i++) {
            //? if >=26.1 {
            CompoundTag f = families.getCompoundOrEmpty(i);
            String key = f.getStringOr("key", "");
            //?} else {
            /*CompoundTag f = families.getCompound(i);
            String key = f.getString("key");
            *///?}
            if (q.isEmpty() || fold(key).contains(q) || fold(name(f).getString()).contains(q)) {
                shown.add(i);
            }
        }
        return shown;
    }

    private static ItemStack icon(CompoundTag family) {
        //? if >=26.1 {
        Identifier icon = Identifier.tryParse(family.getStringOr("icon", ""));
        return icon == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(icon));
        //?} else {
        /*ResourceLocation icon = ResourceLocation.tryParse(family.getString("icon"));
        return icon == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(icon));
        *///?}
    }

    private static Component name(CompoundTag family) {
        ItemStack icon = icon(family);
        //? if >=26.1 {
        return icon.isEmpty() ? Component.literal(family.getStringOr("key", "")) : icon.getHoverName();
        //?} else {
        /*return icon.isEmpty() ? Component.literal(family.getString("key")) : icon.getHoverName();
        *///?}
    }

    private static String fold(String text) {
        return java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private List<Component> details() {
        CompoundTag d = data();
        List<Component> lines = new ArrayList<>();
        //? if >=26.1 {
        String core = d.getStringOr("core", "");
        //?} else {
        /*String core = d.getString("core");
        *///?}
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.core." + (core.isEmpty() ? "none" : core.toLowerCase(Locale.ROOT))));
        if ("BASIC".equals(core)) {
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.corruption"));
            //? if >=26.1 {
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.blight", percent(d.getDoubleOr("blight_threat", 0.0))));
            //?} else {
            /*lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.blight", percent(d.getDouble("blight_threat"))));
            *///?}
        } else if ("STABILIZED".equals(core)) {
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.injection"));
            //? if >=26.1 {
            String substrate = d.getStringOr("substrate", "");
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.substrate",
                    substrate.isEmpty() ? Component.literal("-") : Component.translatable(substrate)));
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.item_dm", dm(d.getLongOr("substrate_units", 0L))));
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.dm", dm(d.getLongOr("dm", 0L)), dm(MatterValues.BUFFER_UNITS)));
            //?} else {
            /*String substrate = d.getString("substrate");
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.substrate",
                    substrate.isEmpty() ? Component.literal("-") : Component.translatable(substrate)));
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.item_dm", dm(d.getLong("substrate_units"))));
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.dm", dm(d.getLong("dm")), dm(MatterValues.BUFFER_UNITS)));
            *///?}
        } else {
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.core_required"));
        }
        //? if >=26.1 {
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.dimension", d.getStringOr("dimension", "")));
        if (d.getDoubleOr("empty_share", 0.0) > 0) {
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.void", percent(d.getDoubleOr("empty_share", 0.0))));
        }
        lines.add(Component.translatable("gui.dimensionalfluxminer.rate.tooltip", d.getIntOr("rate", 0)));
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.potential", MachineText.number(d.getDoubleOr("potential", 0.0))));
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.actual", MachineText.number(d.getDoubleOr("actual", 0.0))));
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.output_used", d.getIntOr("output_used", 0), MinerControllerBlockEntity.OUTPUT_SLOTS));
        //?} else {
        /*lines.add(Component.translatable("gui.dimensionalfluxminer.miner.dimension", d.getString("dimension")));
        if (d.getDouble("empty_share") > 0) {
            lines.add(Component.translatable("gui.dimensionalfluxminer.miner.details.void", percent(d.getDouble("empty_share"))));
        }
        lines.add(Component.translatable("gui.dimensionalfluxminer.rate.tooltip", d.getInt("rate")));
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.potential", MachineText.number(d.getDouble("potential"))));
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.actual", MachineText.number(d.getDouble("actual"))));
        lines.add(Component.translatable("gui.dimensionalfluxminer.miner.output_used", d.getInt("output_used"), MinerControllerBlockEntity.OUTPUT_SLOTS));
        *///?}
        return lines;
    }

    private List<Component> metrics(CompoundTag d) {
        return List.of(
                //? if >=26.1 {
                Component.translatable("gui.dimensionalfluxminer.miner.dimension", d.getStringOr("dimension", "")),
                Component.translatable("gui.dimensionalfluxminer.miner.potential", MachineText.number(d.getDoubleOr("potential", 0.0))),
                Component.translatable("gui.dimensionalfluxminer.miner.actual", MachineText.number(d.getDoubleOr("actual", 0.0))),
                Component.translatable("gui.dimensionalfluxminer.miner.output_used", d.getIntOr("output_used", 0), MinerControllerBlockEntity.OUTPUT_SLOTS));
                //?} else {
                /*Component.translatable("gui.dimensionalfluxminer.miner.dimension", d.getString("dimension")),
                Component.translatable("gui.dimensionalfluxminer.miner.potential", MachineText.number(d.getDouble("potential"))),
                Component.translatable("gui.dimensionalfluxminer.miner.actual", MachineText.number(d.getDouble("actual"))),
                Component.translatable("gui.dimensionalfluxminer.miner.output_used", d.getInt("output_used"), MinerControllerBlockEntity.OUTPUT_SLOTS));
                *///?}
    }

    private static int selectedCount(CompoundTag d) {
        //? if >=26.1 {
        ListTag families = d.getListOrEmpty("families");
        //?} else {
        /*ListTag families = d.getList("families", Tag.TAG_COMPOUND);
        *///?}
        int n = 0;
        for (int i = 0; i < families.size(); i++) {
            //? if >=26.1 {
            if (families.getCompoundOrEmpty(i).getBooleanOr("selected", false)) {
            //?} else {
            /*if (families.getCompound(i).getBoolean("selected")) {
            *///?}
                n++;
            }
        }
        return n;
    }

    private static MinerStatus minerStatus(CompoundTag d) {
        //? if >=26.1 {
        return parseStatus(d.getStringOr("status", ""));
        //?} else {
        /*return parseStatus(d.getString("status"));
        *///?}
    }

    private static RedstoneMode redstoneMode(CompoundTag d) {
        //? if >=26.1 {
        return d.getBooleanOr("redstone", false) ? RedstoneMode.HIGH : RedstoneMode.IGNORED;
        //?} else {
        /*return d.getBoolean("redstone") ? RedstoneMode.HIGH : RedstoneMode.IGNORED;
        *///?}
    }

    private static MinerStatus parseStatus(String name) {
        try {
            return MinerStatus.valueOf(name);
        } catch (IllegalArgumentException e) {
            return MinerStatus.MULTIBLOCK_INVALID;
        }
    }

    private static String dm(long units) {
        return dmValue(units) + " DM";
    }

    private static String dmValue(long units) {
        return String.format(Locale.ROOT, "%.1f", units / (double) MatterValues.UNITS_PER_DM);
    }

    private static String percent(double fraction) {
        return String.format(Locale.ROOT, "%.1f%%", fraction * 100.0);
    }
}
