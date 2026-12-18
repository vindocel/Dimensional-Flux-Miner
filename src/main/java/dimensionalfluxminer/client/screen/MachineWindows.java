package dimensionalfluxminer.client.screen;

import dimensionalfluxminer.registry.DfmItems;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import steelframe.api.screen.Window;
import steelframe.api.style.Metrics;

/** Reusable floating windows built on Steelframe {@link Window}: upgrade slot window and read-only info screens. */
final class MachineWindows {
    private static final int LINE_HEIGHT = 10;

    private MachineWindows() {
    }

    /** Upgrade window (156 x 60 outer = 44 content): info display on the left and efficiency upgrade slot on the right. */
    static Window upgrade(String key, Slot slot) {
        ItemStack ghost = new ItemStack(DfmItems.EFFICIENCY_UPGRADE.get());
        return Window.of(key, Component.translatable("gui.dimensionalfluxminer.upgrades"), 156, 44)
                .slot(slot, 131, 11, ghost)
                .content(panel -> panel.paint(c -> {
                    boolean installed = slot.getItem().is(DfmItems.EFFICIENCY_UPGRADE.get());
                    c.steelframeGlass(6, 2, 120, 36);
                    int textColor = c.theme().accent().displayText();
                    int okColor = c.theme().accent().displayText();
                    c.scrollingText(Component.translatable("item.dimensionalfluxminer.efficiency_upgrade").getString(),
                            10, 6, 112, textColor);
                    c.scrollingText(Component.translatable(installed
                            ? "gui.dimensionalfluxminer.upgrade.installed"
                            : "gui.dimensionalfluxminer.upgrade.missing").getString(),
                            10, 6 + LINE_HEIGHT, 112, installed ? okColor : MachineText.SCREEN_WARN);
                    c.scrollingText(Component.translatable("gui.dimensionalfluxminer.upgrade.count",
                            installed ? 1 : 0, 1).getString(),
                            10, 6 + 2 * LINE_HEIGHT, 112, textColor);
                }));
    }

    /** Read-only glass information window sized to the dynamic line list. */
    static Window info(String key, Component title, Supplier<List<Component>> lines) {
        int width = 176;
        return Window.of(key, title, width, 40)
                .sizeWhen((sw, sh) -> new Window.Size(width, Math.max(24, lines.get().size() * LINE_HEIGHT + 16)))
                .content(panel -> panel.paint(c -> {
                    List<Component> list = lines.get();
                    int glassH = Math.max(16, list.size() * LINE_HEIGHT + 8);
                    c.steelframeGlass(6, 2, width - 12, glassH);
                    int textColor = c.theme().accent().displayText();
                    for (int i = 0; i < list.size(); i++) {
                        Component line = list.get(i);
                        Integer explicit = line.getStyle().getColor() != null ? (0xFF000000 | line.getStyle().getColor().getValue()) : null;
                        c.scrollingText(line.getString(), 10, 7 + i * LINE_HEIGHT, width - 20,
                                explicit != null ? explicit : textColor);
                    }
                }));
    }

    /** Side offset from panel left for tabs/buttons if ever fixed. Unused when centered. */
    static int outerHeight(int contentHeight) {
        return Metrics.WINDOW_BAR + contentHeight;
    }
}
