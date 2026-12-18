package dimensionalfluxminer.client.config;

import dimensionalfluxminer.DfmConfig;
import dimensionalfluxminer.DimensionalFluxMiner;
import dimensionalfluxminer.client.screen.GuiThemes;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import steelframe.api.config.ConfigScreen;

/** DFM configuration screen built directly on Steelframe {@link ConfigScreen}. */
public final class DfmConfigScreen {
    private static final Pattern HEX_COLOR = Pattern.compile("#?[0-9a-fA-F]{6}");

    private DfmConfigScreen() {
    }

    public static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (mod, parent) -> create(parent));
    }

    public static Screen create(Screen parent) {
        ConfigScreen.Builder builder = ConfigScreen.builder(parent, DimensionalFluxMiner.MOD_ID)
                .toggle("client", "appearance.dark", false,
                        () -> Boolean.TRUE.equals(GuiThemes.globalPreferences().get("appearance.dark")), value -> { })
                .toggle("client", "appearance.shared", true,
                        () -> Boolean.TRUE.equals(GuiThemes.globalPreferences().get("appearance.shared")), value -> { })
                .choice("client", "appearance.icons", "blue", List.of("blue", "purple", "custom"),
                        () -> String.valueOf(GuiThemes.globalPreferences().get("appearance.icons")), value -> { })
                .string("client", "appearance.color", "EF8B32",
                        () -> String.valueOf(GuiThemes.globalPreferences().get("appearance.color")), value -> { })
                .tab("miner", DfmConfig.SPEC, true, "miner")
                .tab("machines", DfmConfig.SPEC, true, "crusher", "electric_furnace")
                .tabRemaining("world", DfmConfig.SPEC, true, "miner", "crusher", "electric_furnace")
                .values(() -> {
                    Map<String, Object> values = new LinkedHashMap<>(DfmConfig.effectiveValues());
                    values.putAll(GuiThemes.globalPreferences());
                    return values;
                })
                .editable(key -> key.startsWith("appearance.")
                        || Minecraft.getInstance().getSingleplayerServer() != null && DfmConfig.SPEC.isLoaded())
                .readOnly(key -> DfmConfig.scriptedKeys().contains(key)
                        ? Component.translatable("config.dimensionalfluxminer.scripted")
                        : null)
                .validator("appearance.color", raw -> {
                    if (!HEX_COLOR.matcher(raw.trim()).matches()) {
                        throw new IllegalArgumentException("Invalid color");
                    }
                    return raw.trim().replace("#", "").toUpperCase(java.util.Locale.ROOT);
                })
                .onSave((server, changes) -> {
                    if (!server) {
                        Map<String, Object> merged = new LinkedHashMap<>(GuiThemes.globalPreferences());
                        changes.forEach((key, value) -> {
                            if (key.startsWith("appearance.")) {
                                merged.put(key, value);
                            }
                        });
                        GuiThemes.setGlobalPreferences(merged);
                    } else if (!changes.isEmpty()) {
                        DfmConfig.saveValues(changes);
                    }
                });

        DfmConfig.keys().forEach((key, configValue) -> {
            if (configValue.getDefault() instanceof List<?>) {
                builder.listValidator(key, entries -> {
                    try {
                        DfmConfig.checkedValue(key, entries);
                        return true;
                    } catch (IllegalArgumentException invalid) {
                        return false;
                    }
                });
            } else {
                builder.validator(key, raw -> DfmConfig.checkedValue(key, raw));
            }
        });

        builder.preview("appearance.dark", value -> Boolean.TRUE.equals(value)
                        ? "dimensionalfluxminer:textures/gui/config/machine_dark.png"
                        : "dimensionalfluxminer:textures/gui/config/machine_light.png", 416, 234)
                .preview("appearance.icons", value -> switch (String.valueOf(value)) {
                    case "purple" -> "dimensionalfluxminer:textures/gui/config/icons_purple.png";
                    case "custom" -> "dimensionalfluxminer:textures/gui/config/icons_custom.png";
                    default -> "dimensionalfluxminer:textures/gui/config/icons_blue.png";
                }, 416, 234)
                .preview("appearance.shared", "dimensionalfluxminer:textures/gui/config/shared_appearance.png", 416, 234)
                .preview("appearance.color", "dimensionalfluxminer:textures/gui/config/icons_custom.png", 416, 234)
                .preview("corruption.enabled", "dimensionalfluxminer:textures/gui/config/dimensional_death.png", 416, 234);

        addRateTable(builder, "rates_miner",
                "miner.energyPerAttempt", "miner.minimumProductionRate", "miner.maximumProductionRate",
                "miner.speedByLevel", "miner.powerByLevel");
        addRateTable(builder, "rates_crusher",
                "crusher.energyPerOperation", "crusher.speedByLevel", "crusher.powerByLevel");
        addRateTable(builder, "rates_furnace",
                "electric_furnace.furnaceEnergyPerThreeItems", "electric_furnace.speedByLevel",
                "electric_furnace.furnacePowerByLevel");
        addRateTable(builder, "rates_alloy",
                "electric_furnace.alloyEnergyPerOperation", "electric_furnace.alloyPowerByLevel");

        return builder.build();
    }

    private static void addRateTable(ConfigScreen.Builder builder, String image, String... keys) {
        String en = "dimensionalfluxminer:textures/gui/config/" + image + "_en_us.png";
        String pt = "dimensionalfluxminer:textures/gui/config/" + image + "_pt_br.png";
        for (String key : keys) {
            builder.preview(key, en, 340, 292)
                    .previewFor("pt_br", key, pt, 340, 292);
        }
    }
}
