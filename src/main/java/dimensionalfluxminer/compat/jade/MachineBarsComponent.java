package dimensionalfluxminer.compat.jade;

import dimensionalfluxminer.client.screen.MachineText;
import dimensionalfluxminer.registry.DfmFluids;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Client side of the machine bars: the machine energy bar, then the Electric Furnace's stored experience as a Liquid
 * Experience bar in millibuckets, the unit pipes extract it in.
 */
enum MachineBarsComponent implements IBlockComponentProvider {
    INSTANCE;

    /** Experience has no capacity: the bar uses a logarithmic scale, full at 10 000 XP. */
    private static final double XP_FULL_LOG = 4.0;
    private static final int MB_PER_XP = 20;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(DfmJadePlugin.ENERGY)) {
            return;
        }
        //? if >=26.1 {
        long energy = data.getLongOr(DfmJadePlugin.ENERGY, 0L);
        long capacity = Math.max(1, data.getLongOr(DfmJadePlugin.CAPACITY, 0L));
        //?} else {
        /*long energy = data.getLong(DfmJadePlugin.ENERGY);
        long capacity = Math.max(1, data.getLong(DfmJadePlugin.CAPACITY));
        *///?}
        // The energy fill follows the icon color the player picked for this machine (blue, purple or the custom color).
        //? if >=26.1 {
        net.minecraft.core.BlockPos machine = data.contains(DfmJadePlugin.MACHINE)
                ? net.minecraft.core.BlockPos.of(data.getLongOr(DfmJadePlugin.MACHINE, 0L)) : accessor.getPosition();
        //?} else {
        /*net.minecraft.core.BlockPos machine = data.contains(DfmJadePlugin.MACHINE)
                ? net.minecraft.core.BlockPos.of(data.getLong(DfmJadePlugin.MACHINE)) : accessor.getPosition();
        *///?}
        tooltip.add(MachineBarElement.energy(energy / (double) capacity,
                Component.literal(MachineText.compact(energy) + " / " + MachineText.fe(capacity)),
                dimensionalfluxminer.client.screen.GuiThemes.icons(machine),
                dimensionalfluxminer.client.screen.GuiThemes.energyTint(machine)));
        if (data.contains(DfmJadePlugin.XP)) {
            //? if >=26.1 {
            double xp = data.getDoubleOr(DfmJadePlugin.XP, 0.0);
            //?} else {
            /*double xp = data.getDouble(DfmJadePlugin.XP);
            *///?}
            long millibuckets = Math.round(xp * MB_PER_XP);
            Component text = Component.empty().append(DfmFluids.LIQUID_EXPERIENCE_TYPE.get().getDescription())
                    .append(String.format(Locale.ROOT, ": %,d mB", millibuckets));
            tooltip.add(MachineBarElement.fluid(DfmFluids.LIQUID_EXPERIENCE.get(), Math.log10(1 + xp) / XP_FULL_LOG, text));
        }
    }

    @Override
    //? if >=26.1 {
    public Identifier getUid() {
    //?} else {
    /*public ResourceLocation getUid() {
    *///?}
        return DfmJadePlugin.UID;
    }
}
