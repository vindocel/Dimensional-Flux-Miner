package dimensionalfluxminer.client.screen;

import dimensionalfluxminer.machine.RedstoneMode;
import java.util.List;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import steelframe.api.theme.Theme;

/** Shared texts and number formatting of the single-block machine screens. */
public final class MachineText {
    static final int SCREEN_WARN = 0xFFFFD04A;
    static final int SCREEN_ERROR = 0xFFFF5A5A;

    private MachineText() {
    }

    static Component onOff(boolean on) {
        return Component.translatable(on ? "gui.dimensionalfluxminer.on" : "gui.dimensionalfluxminer.off");
    }

    static Component status(CompoundTag d) {
        //? if >=26.1 {
        return Component.translatable("gui.dimensionalfluxminer.status." + d.getStringOr("status", ""));
        //?} else {
        /*return Component.translatable("gui.dimensionalfluxminer.status." + d.getString("status"));
        *///?}
    }

    /** Status line for the inner screens. */
    static Component statusLine(CompoundTag d, Theme theme) {
        //? if >=26.1 {
        int color = switch (d.getStringOr("status", "")) {
        //?} else {
        /*int color = switch (d.getString("status")) {
        *///?}
            case "running" -> theme.accent().displayText();
            case "output_blocked", "redstone_halt", "no_energy" -> SCREEN_ERROR;
            default -> SCREEN_WARN;
        };
        return status(d).copy().withColor(color & 0xFFFFFF);
    }

    /** "Redstone Detection: NORMAL" line of Crusher and Electric Furnace. */
    static Component redstone(CompoundTag d) {
        return Component.translatable("gui.dimensionalfluxminer.redstone_control",
                //? if >=26.1 {
                Component.translatable(RedstoneMode.byName(d.getStringOr("redstone_mode", "")).translationKey()));
                //?} else {
                /*Component.translatable(RedstoneMode.byName(d.getString("redstone_mode")).translationKey()));
                *///?}
    }

    static Component energyLine(CompoundTag d) {
        //? if >=26.1 {
        return Component.translatable("gui.dimensionalfluxminer.energy", fe(d.getLongOr("fe", 0L)), fe(Math.max(1, d.getLongOr("fe_capacity", 0L))));
        //?} else {
        /*return Component.translatable("gui.dimensionalfluxminer.energy", fe(d.getLong("fe")), fe(Math.max(1, d.getLong("fe_capacity"))));
        *///?}
    }

    static List<Component> energyTooltip(CompoundTag d) {
        return List.of(
                energyLine(d),
                //? if >=26.1 {
                Component.translatable("gui.dimensionalfluxminer.power_limit", fe(d.getLongOr("power", 0L)) + "/t"));
                //?} else {
                /*Component.translatable("gui.dimensionalfluxminer.power_limit", fe(d.getLong("power")) + "/t"));
                *///?}
    }

    public static String compact(long value) {
        if (value < 1000) {
            return Long.toString(value);
        }
        if (value < 1_000_000) {
            return trim(value / 1000.0) + "k";
        }
        if (value < 1_000_000_000L) {
            return trim(value / 1_000_000.0) + "M";
        }
        return trim(value / 1_000_000_000.0) + "G";
    }

    private static String trim(double v) {
        return v >= 100 ? String.format(Locale.ROOT, "%.0f", v) : String.format(Locale.ROOT, "%.1f", v);
    }

    public static String fe(long value) {
        return compact(value) + " FE";
    }

    public static String number(double value) {
        if (value >= 100) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        if (value >= 1) {
            return String.format(Locale.ROOT, "%.2f", value);
        }
        return String.format(Locale.ROOT, "%.4f", value);
    }
}
