package io.github.ChanesCMD.trailcraft.block.entity;

import io.github.ChanesCMD.trailcraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Земля в обрешётке: помнит, из какого блока почвы сделана, чтобы рисовать её текстуру. */
public class CellarWallEarthBlockEntity extends BlockEntity {
    private static final ResourceLocation DEFAULT_SOURCE = BuiltInRegistries.BLOCK.getKey(Blocks.DIRT);
    private ResourceLocation source = DEFAULT_SOURCE;

    public CellarWallEarthBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CELLAR_WALL_EARTH.get(), pos, state);
    }

    public Block sourceBlock() {
        Block block = BuiltInRegistries.BLOCK.get(source);
        return block == null ? Blocks.DIRT : block;
    }

    public BlockState sourceState() {
        return sourceBlock().defaultBlockState();
    }

    public void setSource(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (!id.equals(source)) {
            source = id;
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("source", source.toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation parsed = ResourceLocation.tryParse(tag.getString("source"));
        source = parsed == null ? DEFAULT_SOURCE : parsed;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
