package dev.lfierro.thermaladapted.core;

public record EnergySpec(int capacityFe, int maxReceiveFe, int maxExtractFe, int baseUsePerTickFe) {
    public static final EnergySpec MACHINE_DEFAULT = new EnergySpec(50_000, 1_000, 1_000, 20);
    public static final EnergySpec DYNAMO_DEFAULT = new EnergySpec(50_000, 0, 1_000, 0);
}
