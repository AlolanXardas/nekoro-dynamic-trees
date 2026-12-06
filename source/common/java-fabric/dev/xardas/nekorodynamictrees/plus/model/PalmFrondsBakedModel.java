package dev.xardas.nekorodynamictrees.plus.model;

import java.util.ArrayList;
import java.util.List;

import com.dtteam.dynamictrees.block.leaves.PalmLeavesProperties.DynamicPalmLeavesBlock;
import com.dtteam.dynamictrees.utility.CoordUtils.Surround;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Palm fronds (models with the loader dynamictrees:large_palm_fronds, medium_ or small_), which Dynamic Trees for
 * Fabric does not draw. The geometry is Dynamic Trees' own (Large/Medium/SmallPalmLeavesBakedModel of its NeoForge
 * build): each leaves block with a direction draws the fronds reaching from the palm's top into that direction.
 */
public final class PalmFrondsBakedModel implements BakedModel {
    public enum Size { LARGE, MEDIUM, SMALL }

    private final TextureAtlasSprite texture;
    @SuppressWarnings("unchecked")
    private final List<BakedQuad>[] fronds = new List[8];

    public PalmFrondsBakedModel(Size size, TextureAtlasSprite texture) {
        this.texture = texture;
        for (Surround surr : Surround.values()) {
            fronds[surr.ordinal()] = switch (size) {
                case LARGE -> large(surr);
                case MEDIUM -> medium(surr);
                case SMALL -> small(surr);
            };
        }
    }

    private static float[][] frond(float length, float u) {
        // x, y, z, u, v; two quads, one per side
        return new float[][] {
                {0, 0, length, u, 0.25f}, {0, 1, length, u, 0}, {0, 1, 0, 0, 0}, {0, 0, 0, 0, 0.25f},
                {0, 0, length, u, 0.25f}, {0, 0, 0, 0, 0.25f}, {0, 1, 0, 0, 0}, {0, 1, length, u, 0}};
    }

    private List<BakedQuad> large(Surround surr) {
        List<BakedQuad> quads = new ArrayList<>();
        float[][] data = frond(3, 0.9375f);
        for (int pass = 0; pass < 4; pass++) {
            for (int half = 0; half < 2; half++) {
                float[][] out = new float[8][];
                for (int v = 0; v < 8; v++) {
                    float x = data[v][0] * 1.25f, y = data[v][1], z = data[v][2] * 1.25f;
                    double len = 0.75 - y;
                    double angle = Math.atan2(x, y) + Math.PI * (half == 1 ? 0.8 : -0.8);
                    x = (float) (Math.sin(angle) * len);
                    y = (float) (Math.cos(angle) * len);
                    len = Math.sqrt(y * y + z * z);
                    angle = Math.atan2(y, z) + Math.PI * switch (pass) {
                        case 0 -> -0.29;
                        case 1 -> -0.06;
                        case 2 -> 0.16;
                        default -> 0.32;
                    };
                    y = (float) (Math.sin(angle) * len);
                    z = (float) (Math.cos(angle) * len);
                    len = Math.sqrt(x * x + z * z);
                    angle = Math.atan2(x, z) + (Math.PI / 4) * surr.ordinal() + Math.PI * switch (pass) {
                        case 1 -> 0.185;
                        case 2 -> 0.08;
                        default -> 0.005;
                    };
                    x = (float) (Math.sin(angle) * len) + 0.5f + surr.getOffset().getX();
                    z = (float) (Math.cos(angle) * len) + 0.5f + surr.getOffset().getZ();
                    y += pass == 0 ? 0.125f : pass == 2 ? -0.125f : 0;
                    out[v] = new float[] {x, y, z, data[v][3], data[v][4]};
                }
                addPair(quads, out);
            }
        }
        return quads;
    }

    private List<BakedQuad> medium(Surround surr) {
        List<BakedQuad> quads = new ArrayList<>();
        float[][] data = frond(3, 0.9375f);
        for (int pass = 0; pass < 3; pass++) {
            for (int half = 0; half < 2; half++) {
                if ((pass == 0 && surr.ordinal() % 2 != 0) || (pass == 2 && surr.ordinal() % 2 == 0)) {
                    continue;
                }
                float[][] out = new float[8][];
                for (int v = 0; v < 8; v++) {
                    float x = data[v][0] * 1.25f, y = data[v][1], z = data[v][2] * 1.25f;
                    double len = 0.75 - y;
                    double angle = Math.atan2(x, y) + Math.PI * (half == 1 ? 1.2 : -1.2);
                    x = (float) (Math.sin(angle) * len);
                    y = (float) (Math.cos(angle) * len);
                    len = Math.sqrt(y * y + z * z);
                    angle = Math.atan2(y, z) + Math.PI * (pass == 2 ? 0.28 : pass == 1 ? 0.06 : -0.17);
                    y = (float) (Math.sin(angle) * len);
                    z = (float) (Math.cos(angle) * len);
                    len = Math.sqrt(x * x + z * z);
                    angle = Math.atan2(x, z) + (Math.PI / 4) * surr.ordinal()
                            + Math.PI * (pass == 1 ? -0.065 : pass == 2 ? 0.08 : 0.005);
                    x = (float) (Math.sin(angle) * len) + 0.5f + surr.getOffset().getX();
                    z = (float) (Math.cos(angle) * len) + 0.5f + surr.getOffset().getZ();
                    y += pass == 2 ? -0.125f : pass == 0 ? 0.125f : 0;
                    out[v] = new float[] {x, y, z, data[v][3], data[v][4]};
                }
                addPair(quads, out);
            }
        }
        return quads;
    }

    private List<BakedQuad> small(Surround surr) {
        List<BakedQuad> quads = new ArrayList<>();
        float[][] data = frond(2, 0.625f);
        for (int pass = 0; pass < 2; pass++) {
            for (int half = 0; half < 2; half++) {
                float[][] out = new float[8][];
                for (int v = 0; v < 8; v++) {
                    float x = data[v][0] * 1.25f, y = data[v][1], z = data[v][2] * 1.25f;
                    double len = 0.75 - y;
                    double angle = Math.atan2(x, y) + Math.PI * (half == 1 ? 1.2 : -1.2);
                    x = (float) (Math.sin(angle) * len);
                    y = (float) (Math.cos(angle) * len);
                    len = Math.sqrt(y * y + z * z);
                    angle = Math.atan2(y, z) + Math.PI * (pass == 1 ? -0.17 : -0.3)
                            + 0.1 * ((surr.ordinal() + pass) % 3) - 0.05;
                    y = (float) (Math.sin(angle) * len);
                    z = (float) (Math.cos(angle) * len);
                    len = Math.sqrt(x * x + z * z);
                    angle = Math.atan2(x, z) + (Math.PI / 4) * surr.ordinal() + Math.PI * (pass == 1 ? 0.185 : 0.005);
                    x = (float) (Math.sin(angle) * len) + 0.5f + surr.getOffset().getX();
                    z = (float) (Math.cos(angle) * len) + 0.5f + surr.getOffset().getZ();
                    y += (pass == 0 ? 0 : 0.15f) + 1;
                    out[v] = new float[] {x, y, z, data[v][3], data[v][4]};
                }
                addPair(quads, out);
            }
        }
        return quads;
    }

    private void addPair(List<BakedQuad> quads, float[][] out) {
        for (int first = 0; first < 8; first += 4) {
            int[] vertices = new int[32];
            for (int v = 0; v < 4; v++) {
                float[] d = out[first + v];
                int i = v * 8;
                vertices[i] = Float.floatToRawIntBits(d[0]);
                vertices[i + 1] = Float.floatToRawIntBits(d[1]);
                vertices[i + 2] = Float.floatToRawIntBits(d[2]);
                vertices[i + 3] = -1;
                vertices[i + 4] = Float.floatToRawIntBits(texture.getU(d[3]));
                vertices[i + 5] = Float.floatToRawIntBits(texture.getV(d[4]));
            }
            quads.add(new BakedQuad(vertices, 0, FaceBakery.calculateFacing(vertices), texture, true));
        }
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        if (state == null || side != null || !state.hasProperty(DynamicPalmLeavesBlock.DIRECTION)) {
            return List.of();
        }
        int direction = state.getValue(DynamicPalmLeavesBlock.DIRECTION);
        return direction == 0 ? List.of() : fronds[direction - 1];
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean usesBlockLight() {
        return false;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return texture;
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
