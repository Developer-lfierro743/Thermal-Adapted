package dev.lfierro.thermaladapted.block;

import dev.lfierro.thermaladapted.block.entity.EnergyCellBlockEntity;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class EnergyCellBlock extends Block implements EntityBlock {
    public enum CellTier {
        BASIC("energy_cell", 1_000_000, 5_000, false),
        HARDENED("hardened_energy_cell", 4_000_000, 20_000, false),
        REINFORCED("reinforced_energy_cell", 9_000_000, 45_000, false),
        SIGNALUM("signalum_energy_cell", 16_000_000, 80_000, false),
        RESONANT("resonant_energy_cell", 25_000_000, 125_000, false),
        CREATIVE("creative_energy_cell", 1_000_000, 100_000, true);

        public final String id;
        public final int capacityRf;
        public final int maxTransferRf;
        public final boolean creative;

        CellTier(String id, int capacityRf, int maxTransferRf, boolean creative) {
            this.id = id;
            this.capacityRf = capacityRf;
            this.maxTransferRf = maxTransferRf;
            this.creative = creative;
        }
    }

    private final CellTier tier;

    public EnergyCellBlock(Properties properties, CellTier tier) {
        super(properties);
        this.tier = tier;
    }

    public CellTier getTier() {
        return tier;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MenuProvider provider) {
                serverPlayer.openMenu(provider);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyCellBlockEntity(pos, state, tier);
    }

    @Override
    @SuppressWarnings("unchecked")
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.ENERGY_CELL.get()) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<EnergyCellBlockEntity>) EnergyCellBlockEntity::serverTick;
    }
}
