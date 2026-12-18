package dimensionalfluxminer.client.screen;

import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import steelframe.api.bind.Bind;
import steelframe.api.icon.Icons;
import steelframe.api.screen.ColorPicker;
import steelframe.api.screen.Window;
import steelframe.api.style.Metrics;
import steelframe.api.theme.Theme;
import steelframe.api.widget.Button;
import steelframe.api.widget.ColorButton;
import steelframe.api.widget.ColorSwatches;
import steelframe.api.widget.Slider;
import steelframe.api.widget.Toggle;

/** Local appearance preferences and sound volume of one machine, built on Steelframe widgets and {@link ColorPicker}. */
final class ThemeWindow {
    private static final String THEME = "gui.dimensionalfluxminer.theme.";
    private static final int WIDTH = 224;
    private static final int INSET = 12;
    private static final int CONTENT_W = WIDTH - 2 * INSET;
    private static final int GAP = 4;
    private static final int PALETTE_W = 8 * ColorSwatches.STEP_X - 1;
    private static final DyeColor[] EXTRA_DYES = {
            DyeColor.RED, DyeColor.PINK, DyeColor.MAGENTA, DyeColor.YELLOW, DyeColor.LIME, DyeColor.GREEN,
            DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.BROWN, DyeColor.WHITE, DyeColor.LIGHT_GRAY,
            DyeColor.GRAY
    };

    private ThemeWindow() {
    }

    static Window create(MachineScreen<?> screen) {
        boolean hasSound = !(screen instanceof TankScreen);
        int halfWidth = (CONTENT_W - GAP) / 2;
        int contentHeight = hasSound ? 174 : 132;
        BlockPos pos = screen.machinePos();
        int previewX = INSET + PALETTE_W + 6;
        int previewW = INSET + CONTENT_W - previewX;

        int defaultRgb = IconColor.BLUE.preview(0) & 0xFFFFFF;
        int purpleRgb = IconColor.PURPLE.preview(0) & 0xFFFFFF;
        int[] swatchColors = new int[16];
        Component[] swatchNames = new Component[16];
        swatchColors[0] = defaultRgb;
        swatchNames[0] = Component.translatable(THEME + "blue");
        swatchColors[1] = purpleRgb;
        swatchNames[1] = Component.translatable(THEME + "purple");
        swatchColors[2] = GuiThemes.DEFAULT_CUSTOM_COLOR;
        swatchNames[2] = Component.translatable("color.minecraft.orange");
        for (int i = 0; i < EXTRA_DYES.length; i++) {
            DyeColor dye = EXTRA_DYES[i];
            swatchColors[3 + i] = dye.getTextureDiffuseColor() & 0xFFFFFF;
            swatchNames[3 + i] = Component.translatable("color.minecraft." + dye.getName());
        }

        return Window.of("theme", Component.translatable("gui.dimensionalfluxminer.theme"), WIDTH, contentHeight)
                .content(panel -> {
                    panel.paint(c -> {
                        int text = c.theme().text();
                        c.panelText(Component.translatable(THEME + "color").getString(), INSET, 6, text);
                        c.panelText(Component.translatable(THEME + "accent").getString(), INSET, 48, text);

                        int activeRgb = GuiThemes.icons(pos).preview(GuiThemes.customRgb(pos)) & 0xFFFFFF;
                        c.steelframeGlass(previewX, 60, previewW, 14);
                        c.fill(previewX + 3, 63, previewX + 11, 71, 0xFF000000 | activeRgb);
                        c.scrollingText(String.format(Locale.ROOT, "#%06X", activeRgb),
                                previewX + 15, 63, previewW - 18, c.theme().accent().displayText());

                        c.fillChrome(INSET, 102, WIDTH - INSET, 103, 0xFF8B8B8B);

                        String applyLabel = Component.translatable(THEME + "apply_all.label").getString();
                        int applyRoom = CONTENT_W - Metrics.SWITCH_WIDTH - GAP;
                        c.scrollingPanelText(applyLabel, INSET, 112, applyRoom, text);

                        if (hasSound) {
                            c.fillChrome(INSET, 130, WIDTH - INSET, 131, 0xFF8B8B8B);
                            int volume = GuiThemes.volume(pos);
                            Component level = volume == 0
                                    ? Component.translatable("gui.dimensionalfluxminer.theme.volume.mute")
                                    : Component.literal(volume + "%");
                            Component label = Component.translatable("gui.dimensionalfluxminer.theme.volume", level);
                            c.centeredPanelText(label.getString(), INSET, 138, CONTENT_W, text);
                        }
                    });

                    panel.add(ColorButton.of(() -> Theme.LIGHT.panel(), () -> GuiThemes.choose(pos, false))
                            .label(Component.translatable(THEME + "light"))
                            .selectedWhen(() -> !GuiThemes.dark(pos))
                            .size(halfWidth, 22), INSET, 18);

                    panel.add(ColorButton.of(() -> Theme.DARK.panel(), () -> GuiThemes.choose(pos, true))
                            .label(Component.translatable(THEME + "dark"))
                            .selectedWhen(() -> GuiThemes.dark(pos))
                            .size(halfWidth, 22), INSET + halfWidth + GAP, 18);

                    Window picker = ColorPicker.window("theme.custom_color",
                            () -> GuiThemes.customRgb(pos),
                            rgb -> GuiThemes.chooseCustom(pos, rgb));

                    Bind<Integer> paletteBind = Bind.of(
                            () -> GuiThemes.icons(pos).preview(GuiThemes.customRgb(pos)) & 0xFFFFFF,
                            rgb -> {
                                if (rgb == defaultRgb) {
                                    GuiThemes.chooseAccent(pos, IconColor.BLUE);
                                } else if (rgb == purpleRgb) {
                                    GuiThemes.chooseAccent(pos, IconColor.PURPLE);
                                } else {
                                    GuiThemes.chooseCustom(pos, rgb);
                                }
                            });
                    panel.add(ColorSwatches.of(paletteBind)
                            .colors(swatchColors)
                            .names(swatchNames)
                            .onRightClick(rgb -> screen.openWindow(picker)), INSET, 60);

                    panel.add(Button.text(Component.translatable(THEME + "custom"), () -> screen.openWindow(picker))
                            .activeWhen(() -> GuiThemes.icons(pos) == IconColor.CUSTOM)
                            .size(previewW, 17), previewX, 76);

                    int switchX = INSET + CONTENT_W - Metrics.SWITCH_WIDTH;
                    panel.add(Toggle.of(Bind.of(() -> GuiThemes.applyToAll(), value -> GuiThemes.setApplyToAll(pos, value)))
                            .tooltip(() -> {
                                boolean all = GuiThemes.applyToAll();
                                return List.of(
                                        Component.translatable(THEME + "apply_all", MachineText.onOff(all)),
                                        Component.translatable(THEME + (all ? "apply_all.on" : "apply_all.off"))
                                                .withStyle(ChatFormatting.GRAY));
                            }), switchX, 109);

                    if (hasSound) {
                        int btn = 15;
                        int sliderW = CONTENT_W - 2 * (btn + GAP);
                        int rowY = 150;
                        panel.add(Button.icon(Icons.MINUS_8, () -> GuiThemes.setVolume(pos, GuiThemes.volume(pos) - 10))
                                .disabledWhen(() -> GuiThemes.volume(pos) <= 0, Component.empty())
                                .size(btn, btn), INSET, rowY);
                        panel.add(Slider.of(Bind.of(() -> GuiThemes.volume(pos), v -> GuiThemes.setVolume(pos, v)), 0, 100)
                                .step(10)
                                .width(sliderW)
                                .tooltip(() -> volumeTooltip(pos)), INSET + btn + GAP, rowY + 1);
                        panel.add(Button.icon(Icons.PLUS_8, () -> GuiThemes.setVolume(pos, GuiThemes.volume(pos) + 10))
                                .disabledWhen(() -> GuiThemes.volume(pos) >= 100, Component.empty())
                                .size(btn, btn), INSET + btn + GAP + sliderW + GAP, rowY);
                    }
                });
    }

    private static List<Component> volumeTooltip(BlockPos pos) {
        int volume = GuiThemes.volume(pos);
        Component level = volume == 0
                ? Component.translatable("gui.dimensionalfluxminer.theme.volume.mute")
                : Component.literal(volume + "%");
        return List.of(
                Component.translatable("gui.dimensionalfluxminer.theme.volume", level),
                Component.translatable("gui.dimensionalfluxminer.theme.volume.help").withStyle(ChatFormatting.GRAY));
    }
}
