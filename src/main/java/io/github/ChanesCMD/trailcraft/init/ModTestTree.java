package io.github.ChanesCMD.trailcraft.init;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.block.TaperedLogBlock;
import io.github.ChanesCMD.trailcraft.block.ThinLogBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Одно экспериментальное дерево: отдельный саженец, ствол с сужающейся геометрией,
 * ветви двух толщин и собственная листва. Обычные породы и их саженцы не меняются.
 */
public final class ModTestTree {
    /** Саженец растит configured_feature trailcraft:experimental_tree. */
    private static final ResourceKey<ConfiguredFeature<?, ?>> TREE_FEATURE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE,
                    ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "experimental_tree"));
    private static final TreeGrower GROWER = new TreeGrower(TrailCraft.MODID + ":experimental_tree",
            Optional.empty(), Optional.of(TREE_FEATURE), Optional.empty());

    public static final DeferredBlock<Block> TRUNK = reg("experimental_tree_trunk", TaperedLogBlock::new,
            wood(MapColor.WOOD, 2.0f, 2.0f).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BRANCH = reg("experimental_tree_branch", ThinLogBlock::new,
            wood(MapColor.WOOD, 2.0f, 2.0f).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> TWIG = reg("experimental_tree_twig", ThinLogBlock::new,
            wood(MapColor.WOOD, 2.0f, 2.0f).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LEAVES = reg("experimental_tree_leaves", LeavesBlock::new, leafProperties());
    public static final DeferredBlock<Block> SAPLING = reg("experimental_tree_sapling",
            p -> new SaplingBlock(GROWER, p), saplingProperties());

    public static final DeferredItem<BlockItem> TRUNK_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("experimental_tree_trunk", TRUNK);
    public static final DeferredItem<BlockItem> BRANCH_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("experimental_tree_branch", BRANCH);
    public static final DeferredItem<BlockItem> TWIG_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("experimental_tree_twig", TWIG);
    public static final DeferredItem<BlockItem> LEAVES_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("experimental_tree_leaves", LEAVES);
    public static final DeferredItem<BlockItem> SAPLING_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("experimental_tree_sapling", SAPLING);

    /** Все предметы дерева — для творческой вкладки «Деревья». */
    public static final List<DeferredItem<?>> ITEMS =
            List.of(TRUNK_ITEM, BRANCH_ITEM, TWIG_ITEM, LEAVES_ITEM, SAPLING_ITEM);

    /** Вызывается из конструктора мода, чтобы статический блок выполнился до регистрации блоков и предметов. */
    public static void init() {}

    private static DeferredBlock<Block> reg(String name, Function<BlockBehaviour.Properties, ? extends Block> factory,
                                            BlockBehaviour.Properties properties) {
        return ModBlocks.BLOCKS.registerBlock(name, factory, properties);
    }

    private static BlockBehaviour.Properties wood(MapColor color, float hardness, float resistance) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(hardness, resistance)
                .sound(SoundType.WOOD).ignitedByLava();
    }

    private static BlockBehaviour.Properties leafProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks()
                .sound(SoundType.GRASS).noOcclusion()
                .isValidSpawn((state, level, pos, entity) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .ignitedByLava().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties saplingProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks()
                .instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY);
    }

    private ModTestTree() {}
}
