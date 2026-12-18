package dimensionalfluxminer.client.screen;

import net.neoforged.neoforge.fluids.FluidStack;
import steelframe.api.paint.Canvas;
import steelframe.api.widget.FluidGauge;

/** Shared positions and tank artwork for container conversion recipe pages. */
public final class TankRecipeLayout {
    public static final int WIDTH = 154;
    public static final int HEIGHT = 72;
    public static final int INPUT_ITEM_X = 42;
    public static final int OUTPUT_ITEM_X = 94;
    public static final int ITEM_Y = 28;
    public static final int FLUID_Y = 4;
    public static final int INPUT_FLUID_X = 4;
    public static final int OUTPUT_FLUID_X = WIDTH - INPUT_FLUID_X - FluidGauge.MIN_WIDTH;

    private TankRecipeLayout() {
    }

    public static int fluidX(boolean filling) {
        return filling ? INPUT_FLUID_X : OUTPUT_FLUID_X;
    }

    public static void drawEmptySideAndArrow(Canvas c, int x, int y, boolean filling) {
        FluidGauge.draw(c, x + fluidX(!filling), y + FLUID_Y, FluidGauge.MIN_WIDTH, FluidStack.EMPTY, 1);
        int color = c.theme().chrome(0xFF888888);
        c.fill(x + 69, y + 34, x + 79, y + 37, color);
        for (int i = 0; i < 6; i++) {
            c.fill(x + 77 + i, y + 30 + i, x + 78 + i, y + 41 - i, color);
        }
    }
}
