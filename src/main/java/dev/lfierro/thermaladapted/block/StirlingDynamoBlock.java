package dev.lfierro.thermaladapted.block;

import dev.lfierro.thermaladapted.block.entity.StirlingDynamoBlockEntity;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class StirlingDynamoBlock extends Block implements EntityBlock {
    public enum DynamoType {
        STIRLING("stirling_dynamo", 40_000, 40),
        MAGMATIC("magmatic_dynamo", 60_000, 80),
        COMPRESSION("compression_dynamo", 60_000, 80),
        NUMISMATIC("numismatic_dynamo", 60_000, 80),
        LAPIDARY("lapidary_dynamo", 60_000, 80),
        DISENCHANTMENT("disenchantment_dynamo", 60_000, 80),
        GOURMAND("gourmand_dynamo", 50_000, 60);

        public final String id;
        public final int capacityRf;
        public final int rfPerTick;

        DynamoType(String id, int capacityRf, int rfPerTick) {
            this.id = id;
            this.capacityRf = capacityRf;
            this.rfPerTick = rfPerTick;
        }
    }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final DynamoType dynamoType;

    public StirlingDynamoBlock(Properties properties) {
        this(properties, DynamoType.STIRLING);
    }

    public StirlingDynamoBlock(Properties properties, DynamoType dynamoType) {
        super(properties);
        this.dynamoType = dynamoType;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(LIT, false));
    }

    public DynamoType getDynamoType() {
        return dynamoType;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getClickedFace())
                .setValue(LIT, false);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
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
        return new StirlingDynamoBlockEntity(pos, state, dynamoType);
    }

    @Override
    @SuppressWarnings("unchecked")
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.STIRLING_DYNAMO.get()) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<StirlingDynamoBlockEntity>) StirlingDynamoBlockEntity::serverTick;
    }
}
