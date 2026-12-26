package dev.lfierro.thermaladapted.block;

import dev.lfierro.thermaladapted.core.EnergySpec;
import net.minecraft.world.level.block.Block;

public class MachineFrameBlock extends Block {
    private final EnergySpec energySpec;

    public MachineFrameBlock(Properties properties) {
        this(properties, EnergySpec.MACHINE_DEFAULT);
    }

    public MachineFrameBlock(Properties properties, EnergySpec energySpec) {
        super(properties);
        this.energySpec = energySpec;
    }

    public EnergySpec energySpec() {
        return energySpec;
    }
}
