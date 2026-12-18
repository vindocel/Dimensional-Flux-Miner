package dimensionalfluxminer.client.screen;

import dimensionalfluxminer.DimensionalFluxMiner;
import dimensionalfluxminer.furnace.ElectricFurnaceMode;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.util.Mth;
import steelframe.api.paint.Canvas;

/**
 * The Electric Furnace processing element (inputs, pipes, heat chamber, outputs), shared by the machine screen and
 * the recipe viewers.
 */
public final class ElectricFurnaceLayout {
    //? if >=26.1 {
    private static final Identifier HEAT = DimensionalFluxMiner.id("textures/gui/electric_furnace/heat.png");
    //?} else {
    /*private static final ResourceLocation HEAT = DimensionalFluxMiner.id("textures/gui/electric_furnace/heat.png");
    *///?}

    public static final int WIDTH = 68;
    public static final int HEIGHT = 75;
    public static final int[] INPUT_X = {0, 25, 50};
    public static final int INPUT_Y = 0;
    public static final int OUTPUT_Y = 57;
    public static final int HEAT_HEIGHT = 10;
    public static final int BURNER_CENTER = 40;
    public static final int CHAMBER_X = 24;
    public static final int CHAMBER_Y = 28;
    public static final int CHAMBER_W = 21;
    public static final int CHAMBER_H = 19;

    public enum Variant {
        FURNACE("element_furnace", new int[]{0, 25, 50}, new int[]{26, 33, 41}, 35),
        ALLOY("element_alloy", new int[]{13, 38}, new int[]{27, 33, 39}, 32),
        ALL("element_alloy_furnace", new int[]{0, 25, 50}, new int[]{26, 33, 41}, 35);

        //? if >=26.1 {
        private final Identifier texture;
        //?} else {
        /*private final ResourceLocation texture;
        *///?}
        public final int[] outputX;
        public final int[] heatX;
        public final int heatY;

        Variant(String texture, int[] outputX, int[] heatX, int heatY) {
            this.texture = DimensionalFluxMiner.id("textures/gui/electric_furnace/" + texture + ".png");
            this.outputX = outputX;
            this.heatX = heatX;
            this.heatY = heatY;
        }

        public static Variant of(ElectricFurnaceMode mode) {
            return switch (mode) {
                case NORMAL -> FURNACE;
                case ALLOY -> ALLOY;
                case ALL -> ALL;
            };
        }
    }

    private ElectricFurnaceLayout() {
    }

    public static void drawElement(Canvas c, int x, int y, Variant variant) {
        c.texture(variant.texture, x, y, WIDTH, HEIGHT, WIDTH, HEIGHT, c.theme().chrome(0xFFFFFFFF));
    }

    public static void heat(Canvas c, int x, int y, double progress) {
        int removed = Math.min(HEAT_HEIGHT, (int) Math.floor(Mth.clamp(progress, 0, 1) * HEAT_HEIGHT));
        if (removed >= HEAT_HEIGHT) {
            return;
        }
        c.texture(HEAT, x, y + removed, 2, HEAT_HEIGHT - removed,
                0, removed, 2, HEAT_HEIGHT - removed, 2, HEAT_HEIGHT, 0xFFFFFFFF);
    }

    public static void previewHeat(Canvas c, int x, int y, Variant variant, long cycleMs) {
        double progress = (Util.getMillis() % cycleMs) / (double) cycleMs;
        for (int hx : variant.heatX) {
            heat(c, x + hx, y + variant.heatY, progress);
        }
    }
}
