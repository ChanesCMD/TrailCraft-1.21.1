package io.github.ChanesCMD.trailcraft.client.model;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Земля в обрешётке рисуется обычной моделью почвы (стандартный свет и AO); рамка —
 * отдельными квадами той же модели блока. Соседство считается в {@link #getModelData} по
 * 3×3×3 вокруг блока и кладётся в ModelData: block state для 64 сочетаний соседей не нужен,
 * а внутренние углы остаются как у прежнего BER.
 */
public class FramedSoilModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Integer> NEIGHBORS = new ModelProperty<>();
    private static final int SIZE = 3;
    private static final int CENTER = (SIZE * SIZE * SIZE) / 2;

    private record Face(Direction up, Direction left) {}

    private static final Face[] FACES = new Face[6];

    static {
        FACES[Direction.NORTH.get3DDataValue()] = new Face(Direction.UP, Direction.EAST);
        FACES[Direction.SOUTH.get3DDataValue()] = new Face(Direction.UP, Direction.WEST);
        FACES[Direction.EAST.get3DDataValue()] = new Face(Direction.UP, Direction.SOUTH);
        FACES[Direction.WEST.get3DDataValue()] = new Face(Direction.UP, Direction.NORTH);
        FACES[Direction.UP.get3DDataValue()] = new Face(Direction.NORTH, Direction.WEST);
        FACES[Direction.DOWN.get3DDataValue()] = new Face(Direction.SOUTH, Direction.EAST);
    }

    private static volatile FrameQuads quads;

    public FramedSoilModel(BakedModel original) {
        super(original);
    }

    /** Сбрасывается при перезагрузке ресурсов (ClientEvents.wrapPipeModels). */
    public static void clearCache() {
        quads = null;
    }

    @Override
    public @NotNull ModelData getModelData(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos,
                                           @NotNull BlockState state, @NotNull ModelData data) {
        int mask = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    int bit = index(dx, dy, dz);
                    if (bit != CENTER && level.getBlockState(pos.offset(dx, dy, dz)).is(ModBlocks.CELLAR_EARTH.get())) {
                        mask |= 1 << bit;
                    }
                }
            }
        }
        return super.getModelData(level, pos, state, data).derive().with(NEIGHBORS, mask).build();
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand,
                                                      @NotNull ModelData data) {
        // Вся модель в cutout: непрозрачная почва рисуется так же, а у рамки работает alpha-cutout.
        return ChunkRenderTypeSet.of(RenderType.cutout());
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand,
                                             @NotNull ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> base = super.getQuads(state, side, rand, data, renderType);
        if (side == null || (renderType != null && renderType != RenderType.cutout())) {
            return base;
        }
        Integer packed = data.get(NEIGHBORS);
        int mask = packed == null ? 0 : packed;
        List<BakedQuad> out = new ArrayList<>(base.size() + 5);
        out.addAll(base);
        addFrameQuads(out, side, mask);
        return out;
    }

    private static void addFrameQuads(List<BakedQuad> out, Direction side, int mask) {
        FrameQuads cache = quads();
        Face face = FACES[side.get3DDataValue()];
        Direction down = face.up.getOpposite();
        Direction right = face.left.getOpposite();

        boolean top = same(mask, face.up);
        boolean bottom = same(mask, down);
        boolean left = same(mask, face.left);
        boolean rightSame = same(mask, right);

        int border = (!top ? 1 : 0) | (!rightSame ? 2 : 0) | (!bottom ? 4 : 0) | (!left ? 8 : 0);
        if (border != 0) {
            out.add(cache.frame[side.get3DDataValue()][border]);
        }

        // Внутренние углы: соседние стороны соединены, а диагональный блок отсутствует.
        if (top && left && !same(mask, face.up, face.left)) {
            out.add(cache.inner[side.get3DDataValue()][0]);
        }
        if (top && rightSame && !same(mask, face.up, right)) {
            out.add(cache.inner[side.get3DDataValue()][1]);
        }
        if (bottom && left && !same(mask, down, face.left)) {
            out.add(cache.inner[side.get3DDataValue()][2]);
        }
        if (bottom && rightSame && !same(mask, down, right)) {
            out.add(cache.inner[side.get3DDataValue()][3]);
        }
    }

    private static boolean same(int mask, Direction... dirs) {
        int dx = 0;
        int dy = 0;
        int dz = 0;
        for (Direction dir : dirs) {
            dx += dir.getStepX();
            dy += dir.getStepY();
            dz += dir.getStepZ();
        }
        return (mask & (1 << index(dx, dy, dz))) != 0;
    }

    private static int index(int dx, int dy, int dz) {
        return (dx + 1) * SIZE * SIZE + (dy + 1) * SIZE + (dz + 1);
    }

    private static FrameQuads quads() {
        FrameQuads current = quads;
        if (current == null) {
            synchronized (FramedSoilModel.class) {
                current = quads;
                if (current == null) {
                    current = new FrameQuads();
                    quads = current;
                }
            }
        }
        return current;
    }

    private static final class FrameQuads {
        private static final String[] INNER_NAMES = {"inner_tl", "inner_tr", "inner_bl", "inner_br"};
        private static final String[] FACE_NAMES = new String[16];
        final BakedQuad[][] frame = new BakedQuad[6][16];
        final BakedQuad[][] inner = new BakedQuad[6][4];

        static {
            for (int bits = 1; bits < 16; bits++) {
                StringBuilder name = new StringBuilder("frame");
                if ((bits & 1) != 0) {
                    name.append("_top");
                }
                if ((bits & 2) != 0) {
                    name.append("_right");
                }
                if ((bits & 4) != 0) {
                    name.append("_bottom");
                }
                if ((bits & 8) != 0) {
                    name.append("_left");
                }
                FACE_NAMES[bits] = name.toString();
            }
        }

        private FrameQuads() {
            for (Direction direction : Direction.values()) {
                int face = direction.get3DDataValue();
                for (int bits = 1; bits < 16; bits++) {
                    TextureAtlasSprite sprite = sprite(FACE_NAMES[bits]);
                    frame[face][bits] = quad(direction, sprite, false);
                }
                for (int i = 0; i < 4; i++) {
                    inner[face][i] = quad(direction, sprite(INNER_NAMES[i]), true);
                }
            }
        }

        private static TextureAtlasSprite sprite(String name) {
            return Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS)
                    .getSprite(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "block/cellar_frame/" + name));
        }

        private static BakedQuad quad(Direction face, TextureAtlasSprite sprite, boolean inner) {
            float[][] corners = corners(face);
            float offset = inner ? 0.0015F : 0.001F;
            float nx = face.getStepX() * offset;
            float ny = face.getStepY() * offset;
            float nz = face.getStepZ() * offset;

            QuadBakingVertexConsumer builder = new QuadBakingVertexConsumer();
            builder.setSprite(sprite);
            builder.setDirection(face);
            builder.setShade(true);
            builder.setHasAmbientOcclusion(true);
            for (int i = 0; i < 4; i++) {
                float u = (face == Direction.DOWN ? 1.0F - (i < 2 ? 0.0F : 1.0F) : (i < 2 ? 0.0F : 1.0F));
                float v = (i == 1 || i == 2) ? 1.0F : 0.0F;
                builder.addVertex(corners[i][0] + nx, corners[i][1] + ny, corners[i][2] + nz)
                        .setColor(255, 255, 255, 255)
                        .setUv(sprite.getU(u), sprite.getV(v))
                        .setUv2(0, 0)
                        .setNormal(face.getStepX(), face.getStepY(), face.getStepZ());
            }
            return builder.bakeQuad();
        }

        /** Вершины грани в порядке FaceInfo (0 — верхний левый угол, 1 — нижний левый и т. д.). */
        private static float[][] corners(Direction face) {
            return switch (face) {
                case DOWN -> new float[][]{{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}};
                case UP -> new float[][]{{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}};
                case NORTH -> new float[][]{{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}};
                case SOUTH -> new float[][]{{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}};
                case WEST -> new float[][]{{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}};
                case EAST -> new float[][]{{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}};
            };
        }
    }
}
