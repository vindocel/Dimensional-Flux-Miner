package dimensionalfluxminer.client.screen;

import java.util.Locale;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import steelframe.api.Steelframe;
import steelframe.api.theme.Accent;

/**
 * Theme color the player picks for a machine (blue by default, purple, or a custom color). It sets the Steelframe
 * {@link Accent} of the screens, tints the energy fill in Jade tooltips, colors the active Electric Furnace mode icon,
 * and tints the animated terminal of the machines in the world.
 */
public enum IconColor {
    BLUE(0xFF20C8D1, "energy_shimmer_sheet"),
    PURPLE(0xFF9366DE, "energy_shimmer_sheet_neutral"),
    CUSTOM(0xFFEF8B32, "energy_shimmer_sheet_neutral");

    private final int preview;
    //? if >=26.1 {
    private final Identifier energySheet;
    //?} else {
    /*private final ResourceLocation energySheet;
    *///?}

    IconColor(int preview, String energySheet) {
        this.preview = preview;
        this.energySheet = Steelframe.id("textures/gui/gauge/" + energySheet + ".png");
    }

    /** Name saved in the player's settings file and used in the translation key ({@code blue}, {@code purple}, ...). */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The color saved as {@code id}; blue (the default) when unknown, including the former white choice. */
    static IconColor byId(String id) {
        for (IconColor color : values()) {
            if (color.id().equals(id)) {
                return color;
            }
        }
        return BLUE;
    }

    /** Steelframe screen accent for this choice. */
    Accent accent(int customRgb) {
        return switch (this) {
            case BLUE -> Accent.DEFAULT;
            case PURPLE -> Accent.of(0x9366DE);
            case CUSTOM -> Accent.of(customRgb & 0xFFFFFF);
        };
    }

    /** Preview swatch color (0xAARRGGBB) in the theme window. */
    int preview(int customRgb) {
        return this == CUSTOM ? (0xFF000000 | (customRgb & 0xFFFFFF)) : preview;
    }

    /**
     * Color (0xRRGGBB) of the animated terminal of the machines in the world, over its neutral gray texture: the hue of
     * the theme color at a mid lightness, so light colors such as purple do not wash out to pink.
     */
    public int terminalRgb(int customRgb) {
        int base = switch (this) {
            case BLUE -> 0x45E5E9;
            case PURPLE -> 0xC6A5FF;
            case CUSTOM -> customRgb & 0xFFFFFF;
        };
        return terminal(base);
    }

    /** Vertex color of the energy fill in Jade tooltips: white on blue sheet, accent tint on neutral sheet. */
    public int energyTint(int customRgb) {
        return switch (this) {
            case BLUE -> 0xFFFFFFFF;
            case PURPLE -> 0xFF9366DE;
            case CUSTOM -> 0xFF000000 | (customRgb & 0xFFFFFF);
        };
    }

    /** Shimmering energy fill (42 frames of 8 x 66); Steelframe neutral sheet for purple and custom colors. */
    //? if >=26.1 {
    public Identifier energySheet() {
    //?} else {
    /*public ResourceLocation energySheet() {
    *///?}
        return energySheet;
    }

    private static int terminal(int rgb) {
        float[] c = hsl(rgb);
        return hslToRgb(c[0], Math.min(0.8F, c[1]), Math.max(0.45F, Math.min(0.60F, c[2]))) & 0xFFFFFF;
    }

    private static float[] hsl(int rgb) {
        float r = (rgb >> 16 & 0xFF) / 255F, g = (rgb >> 8 & 0xFF) / 255F, b = (rgb & 0xFF) / 255F;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        float l = (max + min) / 2;
        float s = delta == 0 ? 0 : delta / (1 - Math.abs(2 * l - 1));
        float h = 0;
        if (delta != 0) {
            if (max == r) {
                h = ((g - b) / delta) % 6;
            } else if (max == g) {
                h = (b - r) / delta + 2;
            } else {
                h = (r - g) / delta + 4;
            }
            h /= 6;
            if (h < 0) {
                h += 1;
            }
        }
        return new float[]{h, s, l};
    }

    private static int hslToRgb(float h, float s, float l) {
        float c = (1 - Math.abs(2 * l - 1)) * s;
        float hh = h * 6, x = c * (1 - Math.abs(hh % 2 - 1));
        float rr, gg, bb;
        if (hh < 1) { rr = c; gg = x; bb = 0; }
        else if (hh < 2) { rr = x; gg = c; bb = 0; }
        else if (hh < 3) { rr = 0; gg = c; bb = x; }
        else if (hh < 4) { rr = 0; gg = x; bb = c; }
        else if (hh < 5) { rr = x; gg = 0; bb = c; }
        else { rr = c; gg = 0; bb = x; }
        float m = l - c / 2;
        return 0xFF000000 | channel(rr + m) << 16 | channel(gg + m) << 8 | channel(bb + m);
    }

    private static int channel(float v) {
        return Math.round(Math.max(0, Math.min(1, v)) * 255);
    }
}
