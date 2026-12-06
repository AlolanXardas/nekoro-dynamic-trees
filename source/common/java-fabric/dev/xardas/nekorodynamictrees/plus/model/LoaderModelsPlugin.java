package dev.xardas.nekorodynamictrees.plus.model;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;

import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.model.baked.BasicBranchBlockBakedModel;
import com.dtteam.dynamictrees.model.baked.BasicRootsBlockBakedModel;
import com.dtteam.dynamictrees.model.baked.SurfaceRootBlockBakedModel;
import com.dtteam.dynamictrees.model.baked.ThickBranchBlockBakedModel;
import com.dtteam.dynamictrees.tree.family.Family;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;

/**
 * Models of this mod whose file names a NeoForge model loader ("loader": "dynamictrees:branch", surface_root, roots,
 * large/medium/small_palm_fronds, nekorodynamictrees:cactus). Fabric ignores that field, and Dynamic Trees for Fabric
 * builds branch models from texture paths guessed from the log's name (wrong for most mods, which keep their logs
 * in subfolders) and has no palm fronds. This reads the same files the NeoForge build uses and bakes them here.
 */
public final class LoaderModelsPlugin implements PreparableModelLoadingPlugin<LoaderModelsPlugin.Data> {
    /** Model files with a loader, and the model each single-model block state points to. */
    public record Data(Map<ResourceLocation, JsonObject> models, Map<ResourceLocation, ResourceLocation> blockModels) { }

    public static void register() {
        PreparableModelLoadingPlugin.register(LoaderModelsPlugin::load, new LoaderModelsPlugin());
    }

    private static CompletableFuture<Data> load(ResourceManager manager, Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            Map<ResourceLocation, JsonObject> models = new HashMap<>();
            manager.listResources("models", id -> id.getNamespace().equals(NekoroDynamicTrees.MOD_ID)
                    && id.getPath().endsWith(".json")).forEach((file, resource) -> {
                JsonObject json = read(resource::openAsReader);
                if (json != null && json.has("loader")) {
                    String path = file.getPath();
                    models.put(ResourceLocation.fromNamespaceAndPath(file.getNamespace(),
                            path.substring("models/".length(), path.length() - ".json".length())), json);
                }
            });
            Map<ResourceLocation, ResourceLocation> blockModels = new HashMap<>();
            manager.listResources("blockstates", id -> id.getNamespace().equals(NekoroDynamicTrees.MOD_ID)
                    && id.getPath().endsWith(".json")).forEach((file, resource) -> {
                JsonObject json = read(resource::openAsReader);
                if (json == null || !json.has("variants")) {
                    return;
                }
                // only blocks with a single model (branches, surface roots); others are matched by model id
                JsonObject variants = json.getAsJsonObject("variants");
                if (variants.size() != 1) {
                    return;
                }
                JsonElement value = variants.entrySet().iterator().next().getValue();
                if (value.isJsonObject() && value.getAsJsonObject().has("model")) {
                    ResourceLocation model = ResourceLocation.parse(value.getAsJsonObject().get("model").getAsString());
                    if (models.containsKey(model)) {
                        String path = file.getPath();
                        blockModels.put(ResourceLocation.fromNamespaceAndPath(file.getNamespace(),
                                path.substring("blockstates/".length(), path.length() - ".json".length())), model);
                    }
                }
            });
            return new Data(models, blockModels);
        }, executor);
    }

    private interface Opener {
        Reader open() throws Exception;
    }

    private static JsonObject read(Opener opener) {
        try (Reader reader = opener.open()) {
            JsonElement element = JsonParser.parseReader(reader);
            return element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void onInitializeModelLoader(Data data, ModelLoadingPlugin.Context context) {
        Map<ResourceLocation, BakedModel> cache = new HashMap<>();
        context.modifyModelAfterBake().register(ModelModifier.WRAP_LAST_PHASE, (model, ctx) -> {
            ResourceLocation modelId = data.models().containsKey(ctx.resourceId()) ? ctx.resourceId() : null;
            Block block = null;
            if (ctx.topLevelId() != null) {
                ResourceLocation blockId = ctx.topLevelId().id();
                block = BuiltInRegistries.BLOCK.getOptional(blockId).orElse(null);
                if (modelId == null) {
                    modelId = data.blockModels().get(blockId);
                }
            }
            if (modelId == null) {
                return model;
            }
            BakedModel baked = cache.get(modelId);
            if (baked == null) {
                baked = bake(modelId, data.models().get(modelId), block, ctx.textureGetter());
                if (baked == null) {
                    return model;
                }
                cache.put(modelId, baked);
            }
            return baked;
        });
    }

    private static BakedModel bake(ResourceLocation modelId, JsonObject json, Block block,
            Function<Material, TextureAtlasSprite> sprites) {
        JsonObject textures = json.has("textures") ? json.getAsJsonObject("textures") : new JsonObject();
        return switch (json.get("loader").getAsString()) {
            case "dynamictrees:branch" -> {
                ResourceLocation rings = texture(textures, "rings");
                if (family(modelId, block).map(Family::isThick).orElse(false)) {
                    yield new ThickBranchBlockBakedModel(sprite(sprites, texture(textures, "bark")),
                            sprite(sprites, rings), sprite(sprites, rings.withSuffix("_thick")));
                }
                yield new BasicBranchBlockBakedModel(sprite(sprites, texture(textures, "bark")), sprite(sprites, rings));
            }
            case "dynamictrees:surface_root" -> new SurfaceRootBlockBakedModel(sprite(sprites, texture(textures, "bark")));
            case "dynamictrees:roots" -> new BasicRootsBlockBakedModel(sprite(sprites, texture(textures, "bark")),
                    sprite(sprites, texture(textures, "rings")));
            case "dynamictrees:large_palm_fronds" -> new PalmFrondsBakedModel(PalmFrondsBakedModel.Size.LARGE,
                    sprite(sprites, texture(textures, "frond")));
            case "dynamictrees:medium_palm_fronds" -> new PalmFrondsBakedModel(PalmFrondsBakedModel.Size.MEDIUM,
                    sprite(sprites, texture(textures, "frond")));
            case "dynamictrees:small_palm_fronds" -> new PalmFrondsBakedModel(PalmFrondsBakedModel.Size.SMALL,
                    sprite(sprites, texture(textures, "frond")));
            case "nekorodynamictrees:cactus" -> new CactusBranchBlockBakedModel(texture(textures, "bark"),
                    texture(textures, "rings"), sprites::apply);
            default -> null;
        };
    }

    /** The branch's family: from the block, else from the model name like the NeoForge loader. */
    private static java.util.Optional<Family> family(ResourceLocation modelId, Block block) {
        if (block instanceof BranchBlock branch) {
            return java.util.Optional.ofNullable(branch.getFamily());
        }
        String name = modelId.getPath().replace("block/", "").replace("_branch", "").replace("stripped_", "");
        Family family = Family.REGISTRY.get(ResourceLocation.fromNamespaceAndPath(modelId.getNamespace(), name));
        return family == null || !family.isValid() ? java.util.Optional.empty() : java.util.Optional.of(family);
    }

    private static ResourceLocation texture(JsonObject textures, String key) {
        return textures.has(key) ? ResourceLocation.parse(textures.get(key).getAsString())
                : MissingTextureAtlasSprite.getLocation();
    }

    private static TextureAtlasSprite sprite(Function<Material, TextureAtlasSprite> sprites, ResourceLocation texture) {
        return sprites.apply(new Material(InventoryMenu.BLOCK_ATLAS, texture));
    }
}
