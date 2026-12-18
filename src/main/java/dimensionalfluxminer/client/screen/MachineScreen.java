package dimensionalfluxminer.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dimensionalfluxminer.DimensionalFluxMiner;
import dimensionalfluxminer.compat.RecipeViewers;
import dimensionalfluxminer.menu.MachineMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import steelframe.api.icon.Icon;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.screen.ScreenBuilder;
import steelframe.api.screen.SteelframeContainerScreen;
import steelframe.api.screen.Tab;
import steelframe.api.screen.Window;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.theme.Theme;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetState;

/**
 * Base screen of all Dimensional Flux Miner machines on top of {@link SteelframeContainerScreen}. Holds synced state
 * access, click-button dispatch, theme selection, recipe-viewer logical item lookup ({@link #machineItemAt}), and small
 * shared widgets.
 */
public abstract class MachineScreen<M extends MachineMenu<?>> extends SteelframeContainerScreen<M> {
    static final String OUTPUT_WARNING_TEX = "dimensionalfluxminer:textures/gui/sprites/slot/output_warning.png";
    static final String OUTPUT_SLOT_TEX = "dimensionalfluxminer:textures/gui/sprites/slot/output.png";

    /** A machine item shown on screen (16 x 16 at absolute screen x, y). */
    public record HoveredItem(ItemStack stack, int x, int y) {
    }

    // Initialized lazily because SteelframeContainerScreen invokes build(...) during super(...).
    private List<QueueSlotWidget> queueSlots;
    private Window themeWindow;

    protected MachineScreen(M menu, Inventory inventory, Component title, int width, int height) {
        super(menu, inventory, title, width, height);
    }

    @Override
    protected void build(ScreenBuilder screen) {
        queueSlots().clear();
        screen.theme(this::theme).compactTabs();
        buildMachine(screen);
    }

    private List<QueueSlotWidget> queueSlots() {
        if (queueSlots == null) {
            queueSlots = new ArrayList<>();
        }
        return queueSlots;
    }

    /** Populates machine panel, gauges, logical slots, tabs and windows. */
    protected abstract void buildMachine(ScreenBuilder screen);

    //? if >=26.1 {
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        paintUnderSlots(Canvas.of(g, font, theme()));
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.extractTooltip(g, mouseX, mouseY);
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem()) {
            List<Component> tip = emptySlotTooltip(hoveredSlot);
            if (!tip.isEmpty()) {
                g.setComponentTooltipForNextFrame(font, tip, mouseX, mouseY);
            }
        }
    }
    //?} else {
    /*@Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        paintUnderSlots(Canvas.of(g, font, theme()));
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int x, int y) {
        super.renderTooltip(g, x, y);
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem()) {
            List<Component> tip = emptySlotTooltip(hoveredSlot);
            if (!tip.isEmpty()) {
                g.renderComponentTooltip(font, tip, x, y);
            }
        }
    }
    *///?}

    /** Paints under real container slots (absolute screen coordinates, after slot wells). */
    protected void paintUnderSlots(Canvas c) {
    }

    /** Tooltip shown when hovering an empty real container slot with an empty cursor. */
    protected List<Component> emptySlotTooltip(Slot slot) {
        return List.of();
    }

    protected final BlockPos machinePos() {
        return menu.pos();
    }

    protected final CompoundTag data() {
        return menu.data();
    }

    protected final Theme theme() {
        return GuiThemes.theme(menu.pos());
    }

    protected final void sendButton(int buttonId) {
        if (buttonId >= 0 && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
    }

    protected final Tab themeTab() {
        if (themeWindow == null) {
            themeWindow = ThemeWindow.create(this);
        }
        return Tab.left(Icons.SETTINGS_COMPACT, Component.translatable("gui.dimensionalfluxminer.theme"))
                .opens(themeWindow);
    }

    protected final QueueSlotWidget addQueueSlot(QueueSlotWidget widget) {
        queueSlots().add(widget);
        return widget;
    }

    /** Logical item (input, output, or upgrade queue) under the mouse, for JEI/REI/EMI recipe lookups. */
    public Optional<HoveredItem> machineItemAt(double mouseX, double mouseY) {
        // Ignore the main panel when a floating window covers that spot.
        for (Rect2i area : steelframeAreas()) {
            if (area.getWidth() > Metrics.EAR
                    && mouseX >= area.getX() && mouseY >= area.getY()
                    && mouseX < area.getX() + area.getWidth() && mouseY < area.getY() + area.getHeight()) {
                return Optional.empty();
            }
        }
        for (QueueSlotWidget slot : queueSlots()) {
            int ax = leftPos + slot.x() + 1;
            int ay = topPos + slot.y() + 1;
            if (mouseX >= ax && mouseY >= ay && mouseX < ax + 16 && mouseY < ay + 16) {
                ItemStack stack = slot.currentItem();
                if (!stack.isEmpty()) {
                    return Optional.of(new HoveredItem(stack, ax, ay));
                }
            }
        }
        return Optional.empty();
    }

    /** Transparent click + tooltip zone that opens JEI/REI/EMI categories when clicked. */
    protected final RegionWidget recipeRegion(int x, int y, int w, int h,
                                              //? if >=26.1 {
                                              Supplier<Identifier[]> categories,
                                              //?} else {
                                              /*Supplier<ResourceLocation[]> categories,
                                              *///?}
                                              Supplier<List<Component>> statusLines) {
        return new RegionWidget(x, y, w, h)
                .onClick(() -> RecipeViewers.show(categories.get()))
                .tooltip(() -> {
                    List<Component> lines = new ArrayList<>(statusLines.get());
                    if (RecipeViewers.available()) {
                        lines.add(Component.translatable("gui.dimensionalfluxminer.view_recipes")
                                .withStyle(ChatFormatting.DARK_GRAY));
                    }
                    return lines;
                });
    }

    /** Middle-click creative pick button ID: only valid in creative mode with an empty carried cursor. */
    protected final IntSupplier creativePick(int buttonId) {
        return () -> minecraft != null && minecraft.player != null && minecraft.player.hasInfiniteMaterials()
                && menu.getCarried().isEmpty() ? buttonId : -1;
    }

    /** Faded ghost item hinting what an empty slot accepts (matches Steelframe's slot hint). */
    static void ghost(Canvas c, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) {
            return;
        }
        //? if >=26.1 {
        c.graphics().fakeItem(stack, x, y);
        c.fill(x, y, x + 16, y + 16, 0x908B8B8B);
        //?} else {
        /*var g = c.graphics();
        g.renderFakeItem(stack, x, y);
        g.pose().pushPose();
        g.pose().translate(0, 0, 190);
        c.fill(x, y, x + 16, y + 16, 0xA08B8B8B);
        g.flush();
        g.pose().popPose();
        *///?}
    }

    static boolean shiftHeld() {
        //? if >=26.1 {
        return Minecraft.getInstance().hasShiftDown();
        //?} else {
        /*return Screen.hasShiftDown();
        *///?}
    }

    static void clickSound() {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    static void itemCountDecorations(Canvas c, ItemStack stack, int x, int y, String text) {
        //? if >=26.1 {
        c.graphics().itemDecorations(c.font(), stack, x, y, text);
        //?} else {
        /*c.graphics().renderItemDecorations(c.font(), stack, x, y, text);
        *///?}
    }

    static void drawRecipeAreas(double x, double y, RecipeViewerAction action) {
        action.run(x, y);
    }

    @FunctionalInterface
    interface RecipeViewerAction {
        void run(double x, double y);
    }

    /** Logical machine queue slot with Steelframe well, optional warning background, count and click-button binding. */
    static final class QueueSlotWidget extends Widget<QueueSlotWidget> {
        private final Supplier<QueueView> queue;
        private final int kindIndex;
        private final BooleanSupplier blocked;
        private final Consumer<Integer> sendButton;
        private final IntUnaryOperator leftButton;
        private final IntUnaryOperator rightButton;
        private int shiftOffset;
        private IntSupplier middlePick;

        QueueSlotWidget(int x, int y, Supplier<QueueView> queue, int kindIndex, BooleanSupplier blocked,
                        Consumer<Integer> sendButton, IntUnaryOperator leftButton, IntUnaryOperator rightButton) {
            super(18, 18);
            at(x, y);
            this.queue = queue;
            this.kindIndex = kindIndex;
            this.blocked = blocked;
            this.sendButton = sendButton;
            this.leftButton = leftButton;
            this.rightButton = rightButton;
        }

        QueueSlotWidget shiftOffset(int offset) {
            this.shiftOffset = offset;
            return this;
        }

        QueueSlotWidget middlePick(IntSupplier pick) {
            this.middlePick = pick;
            return this;
        }

        ItemStack currentItem() {
            if (!isVisible()) {
                return ItemStack.EMPTY;
            }
            QueueView view = queue.get();
            return kindIndex < view.size() ? view.prototype(kindIndex) : ItemStack.EMPTY;
        }

        @Override
        protected boolean focusable() {
            return false;
        }

        @Override
        protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
            if (blocked.getAsBoolean()) {
                c.texture(OUTPUT_WARNING_TEX, x, y, 18, 18, 18, 18, 0xFFFFFFFF);
            } else {
                c.slot(x, y, 18, 18);
            }
            QueueView view = queue.get();
            if (kindIndex < view.size()) {
                ItemStack stack = view.prototype(kindIndex);
                long count = view.count(kindIndex);
                if (!stack.isEmpty() && count > 0) {
                    c.item(stack, x + 1, y + 1);
                    itemCountDecorations(c, stack, x + 1, y + 1, MachineText.compact(count));
                }
            }
            if (state.showsHover()) {
                c.fill(x + 1, y + 1, x + 17, y + 17, 0x80FFFFFF);
            }
        }

        @Override
        protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
            if (button == InputConstants.MOUSE_BUTTON_MIDDLE && middlePick != null) {
                int pickId = middlePick.getAsInt();
                if (pickId >= 0) {
                    sendButton.accept(pickId);
                }
                return true;
            }
            int id = button == InputConstants.MOUSE_BUTTON_RIGHT
                    ? rightButton.applyAsInt(kindIndex)
                    : button == InputConstants.MOUSE_BUTTON_LEFT ? leftButton.applyAsInt(kindIndex) : -1;
            if (id >= 0) {
                if (shiftOffset > 0 && shiftHeld()) {
                    id += shiftOffset;
                }
                sendButton.accept(id);
            }
            return button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT;
        }
    }

    /** Transparent or custom-painted hitbox for progress tooltips, recipe viewer clicks or custom indicators. */
    static final class RegionWidget extends Widget<RegionWidget> {
        @FunctionalInterface
        interface Painter {
            void paint(Canvas c, int x, int y, int w, int h, WidgetState state);
        }

        private Painter painter;
        private Runnable leftClick;
        private Runnable rightClick;

        RegionWidget(int x, int y, int w, int h) {
            super(w, h);
            at(x, y);
        }

        RegionWidget paintWith(Painter painter) {
            this.painter = painter;
            return this;
        }

        RegionWidget onClick(Runnable action) {
            this.leftClick = action;
            return this;
        }

        RegionWidget onRightClick(Runnable action) {
            this.rightClick = action;
            return this;
        }

        @Override
        protected boolean focusable() {
            return false;
        }

        @Override
        protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
            if (painter != null) {
                painter.paint(c, x, y, width, height, state);
            }
        }

        @Override
        protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
            if (button == InputConstants.MOUSE_BUTTON_LEFT && leftClick != null) {
                clickSound();
                leftClick.run();
                return true;
            }
            if (button == InputConstants.MOUSE_BUTTON_RIGHT && rightClick != null) {
                clickSound();
                rightClick.run();
                return true;
            }
            return false;
        }
    }

    //? if >=26.1 {
    static Identifier recipeId(String path) {
        return DimensionalFluxMiner.id(path);
    }
    //?} else {
    /*static ResourceLocation recipeId(String path) {
        return DimensionalFluxMiner.id(path);
    }
    *///?}
}
