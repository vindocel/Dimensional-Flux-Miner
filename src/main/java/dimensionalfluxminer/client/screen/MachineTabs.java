package dimensionalfluxminer.client.screen;

import dimensionalfluxminer.machine.AbstractMachineBlockEntity;
import dimensionalfluxminer.machine.RedstoneMode;
import dimensionalfluxminer.machine.math.RateScale;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import steelframe.api.icon.Icons;
import steelframe.api.screen.Tab;
import steelframe.api.screen.Window;

/** Shared Steelframe side tabs and outlines for Dimensional Flux Miner machine screens. */
final class MachineTabs {
    private static final int[] RATE_COLORS = {
            0xFF65DEF5, 0xFF24ADC7, 0xFF0D798E,
            0xFF65F565, 0xFF24C724, 0xFF0D8E0D,
            0xFFF5657D, 0xFFC7243F, 0xFF8E0D22,
            0xFF6F0D8E
    };

    private MachineTabs() {
    }

    static Tab sideConfig(Window window) {
        return Tab.left(Icons.SIDE_CONFIG_COMPACT, Component.translatable("gui.dimensionalfluxminer.side_config"))
                .opens(window);
    }

    static Tab detailsLeft(Window window) {
        return Tab.left(Icons.STATISTICS_COMPACT, Component.translatable("gui.dimensionalfluxminer.details"))
                .opens(window);
    }

    static Tab detailsRight(Window window) {
        return Tab.right(Icons.STATISTICS_COMPACT, Component.translatable("gui.dimensionalfluxminer.details"))
                .opens(window);
    }

    static Tab upgrades(Window window) {
        return Tab.right(Icons.UPGRADE, Component.translatable("gui.dimensionalfluxminer.upgrades"))
                .opens(window);
    }

    /** Right-hand rate selector tab: draws {@code 1x..10x} over a tiered level bar via Steelframe {@link Tab#levelBadge}. */
    static Tab rate(MachineScreen<?> screen, int nextId, int previousId, Supplier<List<Component>> details) {
        return Tab.right(Icons.CLOCK, Component.empty())
                .onClick(() -> screen.sendButton(nextId))
                .onRightClick(() -> screen.sendButton(previousId))
                .tooltipWhen(() -> {
                    int rate = rate(screen.data());
                    List<Component> lines = new ArrayList<>();
                    lines.add(Component.translatable("gui.dimensionalfluxminer.rate.tooltip", rate));
                    lines.addAll(details.get());
                    lines.add(Component.translatable("gui.dimensionalfluxminer.rate.click").withStyle(ChatFormatting.GRAY));
                    return lines;
                })
                .levelBadge(
                        () -> RateScale.clampLevel(rate(screen.data())) + "x",
                        () -> RateScale.clampLevel(rate(screen.data())) / (double) RateScale.MAX_LEVEL,
                        () -> RATE_COLORS[RateScale.clampLevel(rate(screen.data())) - 1]);
    }

    static Tab redstone(MachineScreen<?> screen) {
        return redstone(screen,
                AbstractMachineBlockEntity.BUTTON_REDSTONE_NEXT,
                AbstractMachineBlockEntity.BUTTON_REDSTONE_PREVIOUS,
                () -> {
                    CompoundTag d = screen.data();
                    //? if >=26.1 {
                    return RedstoneMode.byName(d.getStringOr("redstone_mode", ""));
                    //?} else {
                    /*return RedstoneMode.byName(d.getString("redstone_mode"));
                    *///?}
                },
                () -> {
                    //? if >=26.1 {
                    return screen.data().getBooleanOr("redstone_halt", false);
                    //?} else {
                    /*return screen.data().getBoolean("redstone_halt");
                    *///?}
                });
    }

    static Tab redstone(MachineScreen<?> screen, int nextId, int previousId,
                        Supplier<RedstoneMode> mode, java.util.function.BooleanSupplier halted) {
        return Tab.right(Icons.REDSTONE_IGNORE, Component.empty())
                .atY(h -> h - 30)
                .iconWhen(() -> switch (mode.get()) {
                    case IGNORED -> Icons.REDSTONE_IGNORE;
                    case HIGH -> Icons.REDSTONE_WITH_SIGNAL;
                    case LOW -> Icons.REDSTONE_WITHOUT_SIGNAL;
                })
                .warningWhen(halted)
                .onClick(() -> screen.sendButton(nextId))
                .onRightClick(() -> screen.sendButton(previousId))
                .tooltipWhen(() -> List.of(
                        Component.translatable("gui.dimensionalfluxminer.redstone_control",
                                Component.translatable(mode.get().translationKey()))));
    }

    static Tab problems(MachineScreen<?> screen) {
        return warnings(() -> {
            CompoundTag d = screen.data();
            List<Component> list = new ArrayList<>();
            //? if >=26.1 {
            if (d.getBooleanOr("redstone_halt", false)) {
                list.add(redstoneProblem(RedstoneMode.byName(d.getStringOr("redstone_mode", ""))));
            }
            String status = d.getStringOr("status", "");
            //?} else {
            /*if (d.getBoolean("redstone_halt")) {
                list.add(redstoneProblem(RedstoneMode.byName(d.getString("redstone_mode"))));
            }
            String status = d.getString("status");
            *///?}
            switch (status) {
                case "output_blocked" -> list.add(Component.translatable("gui.dimensionalfluxminer.problem.output_blocked"));
                case "no_energy" -> list.add(Component.translatable("gui.dimensionalfluxminer.problem.no_energy"));
                default -> {
                }
            }
            return list;
        });
    }

    static Tab warnings(Supplier<List<Component>> problems) {
        return Tab.left(Icons.WARNING_16, Component.empty())
                .atY(h -> h - 30)
                .visibleWhen(() -> !problems.get().isEmpty())
                .warningWhen(() -> true)
                .tooltipWhen(problems);
    }

    static Component redstoneProblem(RedstoneMode mode) {
        return Component.translatable(mode == RedstoneMode.LOW
                ? "gui.dimensionalfluxminer.problem.redstone_present"
                : "gui.dimensionalfluxminer.problem.redstone_absent");
    }

    private static int rate(CompoundTag d) {
        //? if >=26.1 {
        return d.getIntOr("rate", 0);
        //?} else {
        /*return d.getInt("rate");
        *///?}
    }
}
