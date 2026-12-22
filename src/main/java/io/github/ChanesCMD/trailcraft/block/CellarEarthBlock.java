package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Земля в деревянной обрешётке. Один блок, состояние {@code soil} выбирает исходную почву;
 * сама почва рисуется обычной моделью блока (стандартный свет и AO), рамка — моделью
 * {@code client/model/FramedSoilModel} по соседям. Block entity и BER больше нет.
 */
public class CellarEarthBlock extends Block {
    public static final MapCodec<CellarEarthBlock> CODEC = simpleCodec(CellarEarthBlock::new);
    public static final EnumProperty<Soil> SOIL = EnumProperty.create("soil", Soil.class);

    public CellarEarthBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SOIL, Soil.DIRT));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SOIL);
    }

    /** Все почвы, которые принимает обрешётка; ванильные и наши, включая корнистые. */
    public enum Soil implements StringRepresentable {
        DIRT(() -> Blocks.DIRT),
        COARSE_DIRT(() -> Blocks.COARSE_DIRT),
        PODZOL(() -> Blocks.PODZOL),
        MYCELIUM(() -> Blocks.MYCELIUM),
        ROOTED_DIRT(() -> Blocks.ROOTED_DIRT),
        MOSS_BLOCK(() -> Blocks.MOSS_BLOCK),
        MUD(() -> Blocks.MUD),
        MUDDY_MANGROVE_ROOTS(() -> Blocks.MUDDY_MANGROVE_ROOTS),
        BUROZEM(() -> ModBlocks.BUROZEM.get()),
        CHERNOZEM(() -> ModBlocks.CHERNOZEM.get()),
        ZHELTOZEM(() -> ModBlocks.ZHELTOZEM.get()),
        PEAT(() -> ModBlocks.PEAT.get()),
        LOAM(() -> ModBlocks.LOAM.get()),
        CLAY_WHITE(() -> ModBlocks.CLAY_WHITE.get()),
        CLAY_BLUE(() -> ModBlocks.CLAY_BLUE.get()),
        CLAY_GRAY(() -> ModBlocks.CLAY_GRAY.get()),
        CLAY_RED(() -> ModBlocks.CLAY_RED.get()),
        SILT(() -> ModBlocks.SILT.get()),
        ROOTED_BUROZEM(() -> ModBlocks.ROOTED_BUROZEM.get()),
        ROOTED_CHERNOZEM(() -> ModBlocks.ROOTED_CHERNOZEM.get()),
        ROOTED_ZHELTOZEM(() -> ModBlocks.ROOTED_ZELTOZEM.get());

        private final Supplier<? extends Block> source;

        Soil(Supplier<? extends Block> source) {
            this.source = source;
        }

        public Block sourceBlock() {
            return source.get();
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Soil byBlock(Block block) {
            for (Soil soil : values()) {
                if (soil.sourceBlock() == block) {
                    return soil;
                }
            }
            return null;
        }
    }

    /** При разрушении возвращает исходную почву, а не предмет самого блока. */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(state.getValue(SOIL).sourceBlock()));
    }

    /** Пипетка в креативе тоже берёт исходную почву. */
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(state.getValue(SOIL).sourceBlock());
    }
}
