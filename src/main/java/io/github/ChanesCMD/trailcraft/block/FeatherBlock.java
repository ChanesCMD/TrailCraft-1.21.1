package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;

/**
 * Перо на земле: маленький блок, как кремень или камушек. Лежит только на твёрдой опоре,
 * под снегом скрывается (blockstate показывает один снег), ПКМ подбирает.
 */
public class FeatherBlock extends BushBlock {
    public static final MapCodec<FeatherBlock> CODEC = simpleCodec(FeatherBlock::new);
    /** Один из шести снимков пера; при установке выбирается случайно. */
    public static final IntegerProperty VARIANT = IntegerProperty.create("variant", 0, 5);
    /** Один из четырёх поворотов пера на земле. */
    public static final IntegerProperty ROTATION = IntegerProperty.create("rotation", 0, 3);
    protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 2.0, 14.0);

    public FeatherBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SnowCover.SNOW, 0).setValue(VARIANT, 0).setValue(ROTATION, 0));
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return SnowCover.has(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        SnowCover.melt(state, level, pos, random);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SnowCover.SNOW, VARIANT, ROTATION);
    }

    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(VARIANT, context.getLevel().getRandom().nextInt(6))
                .setValue(ROTATION, context.getLevel().getRandom().nextInt(4));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.isFaceSturdy(level, pos, Direction.UP);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            List<ItemStack> drops = getDrops(state, server, pos, null, player, player.getMainHandItem());
            level.destroyBlock(pos, false, player);
            for (ItemStack drop : drops) {
                ItemHandlerHelper.giveItemToPlayer(player, drop);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server && !oldState.is(this)) {
            server.getChunk(pos).getData(ModAttachments.FEATHER_BLOCKS).add(pos.asLong());
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (level instanceof ServerLevel server && !newState.is(this)) {
            server.getChunk(pos).getData(ModAttachments.FEATHER_BLOCKS).remove(pos.asLong());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** Сколько перьев сейчас лежит в чанке. */
    public static int count(ServerLevel level, BlockPos pos) {
        return level.getChunk(pos).getData(ModAttachments.FEATHER_BLOCKS).size();
    }
}
