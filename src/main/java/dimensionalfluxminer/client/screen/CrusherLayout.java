package dimensionalfluxminer.client.screen;

import dimensionalfluxminer.DimensionalFluxMiner;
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
 * The Crusher processing mechanism (input slot, pipe, grinding chamber with the mill and two progress bars, output
 * pipe), shared by the machine screen and the recipe viewers.
 */
public final class CrusherLayout {
    //? if >=26.1 {
    private static final Identifier MECHANISM = DimensionalFluxMiner.id("textures/gui/crusher/mechanism.png");
    private static final Identifier MILL = DimensionalFluxMiner.id("textures/gui/crusher/mill.png");
    private static final Identifier MILL_SHEET = DimensionalFluxMiner.id("textures/gui/crusher/mill_sheet.png");
    private static final Identifier PROGRESS_LEFT = DimensionalFluxMiner.id("textures/gui/crusher/progress_left.png");
    private static final Identifier PROGRESS_RIGHT = DimensionalFluxMiner.id("textures/gui/crusher/progress_right.png");
    //?} else {
    /*private static final ResourceLocation MECHANISM = DimensionalFluxMiner.id("textures/gui/crusher/mechanism.png");
    private static final ResourceLocation MILL = DimensionalFluxMiner.id("textures/gui/crusher/mill.png");
    private static final ResourceLocation MILL_SHEET = DimensionalFluxMiner.id("textures/gui/crusher/mill_sheet.png");
    private static final ResourceLocation PROGRESS_LEFT = DimensionalFluxMiner.id("textures/gui/crusher/progress_left.png");
    private static final ResourceLocation PROGRESS_RIGHT = DimensionalFluxMiner.id("textures/gui/crusher/progress_right.png");
    *///?}

    public static final int WIDTH = 109;
    public static final int HEIGHT = 36;
    public static final int PIPE_END = 91;
    public static final int INPUT_X = 0;
    public static final int INPUT_Y = 8;
    public static final int OUTPUT_X = 91;
    public static final int OUTPUT_Y = 8;
    public static final int MILL_X = 31;
    public static final int MILL_Y = 0;
    public static final int LEFT_BAR_X = 28;
    public static final int RIGHT_BAR_X = 74;
    public static final int BAR_Y = 1;
    public static final int BAR_HEIGHT = 34;
    public static final int CHAMBER_X = 27;
    public static final int CHAMBER_WIDTH = 50;

    private static final int MILL_W = 42;
    private static final int MILL_H = 36;
    private static final int MILL_FRAMES = 17;
    private static final long MILL_FRAME_MS = 100;

    private CrusherLayout() {
    }

    /** The mechanism background; {@code width} crops it ({@link #WIDTH} for the whole artwork). */
    public static void drawMechanism(Canvas c, int x, int y, int width) {
        int tint = c.theme().chrome(0xFFFFFFFF);
        c.texture(MECHANISM, x, y, width, HEIGHT, 0, 0, width, HEIGHT, WIDTH, HEIGHT, tint);
    }

    /** The mill: still while idle, turning (one frame every 100 ms) while the machine really processes. */
    public static void drawMill(Canvas c, int x, int y, boolean turning) {
        int tint = c.theme().chrome(0xFFFFFFFF);
        if (turning) {
            int frame = (int) ((Util.getMillis() / MILL_FRAME_MS) % MILL_FRAMES);
            c.texture(MILL_SHEET, x + MILL_X, y + MILL_Y, MILL_W, MILL_H, 0, frame * MILL_H,
                    MILL_W, MILL_H, MILL_W, MILL_H * MILL_FRAMES, tint);
        } else {
            c.texture(MILL, x + MILL_X, y + MILL_Y, MILL_W, MILL_H, MILL_W, MILL_H, tint);
        }
    }

    /** Progress bars: left fills from bottom, right fills from top. */
    public static void drawProgress(Canvas c, int x, int y, double progress) {
        int h = (int) Math.floor(BAR_HEIGHT * Mth.clamp(progress, 0, 1));
        if (h <= 0) {
            return;
        }
        c.texture(PROGRESS_LEFT, x + LEFT_BAR_X, y + BAR_Y + BAR_HEIGHT - h, 2, h,
                0, BAR_HEIGHT - h, 2, h, 2, BAR_HEIGHT, 0xFFFFFFFF);
        c.texture(PROGRESS_RIGHT, x + RIGHT_BAR_X, y + BAR_Y, 2, h,
                0, 0, 2, h, 2, BAR_HEIGHT, 0xFFFFFFFF);
    }

    /** Recipe previews: the mill turns and the bars fill once every {@code cycleMs}. */
    public static void drawPreview(Canvas c, int x, int y, long cycleMs) {
        drawMill(c, x, y, true);
        drawProgress(c, x, y, (Util.getMillis() % cycleMs) / (double) cycleMs);
    }
}
