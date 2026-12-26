package dev.lfierro.thermaladapted.item;

import dev.lfierro.thermaladapted.ThermalAdapted;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class CrescentHammerItem extends Item {
    public CrescentHammerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        String namespace = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace();
        if (!ThermalAdapted.MOD_ID.equals(namespace)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            if (player != null && player.isShiftKeyDown()) {
                level.destroyBlock(pos, true, player);
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.4f);
            } else if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                Direction next = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise();
                level.setBlock(pos, state.setValue(BlockStateProperties.HORIZONTAL_FACING, next), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4f, 1.5f);
            } else if (state.hasProperty(BlockStateProperties.FACING)) {
                Direction current = state.getValue(BlockStateProperties.FACING);
                Direction[] dirs = Direction.values();
                Direction next = dirs[(current.ordinal() + 1) % dirs.length];
                level.setBlock(pos, state.setValue(BlockStateProperties.FACING, next), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4f, 1.5f);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
