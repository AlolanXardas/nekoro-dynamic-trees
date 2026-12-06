package dev.xardas.nekorodynamictrees.croptopia;

import java.util.List;
import java.util.function.Supplier;

import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.deserialization.PropertyAppliers;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.tree.species.Species;
import com.google.gson.JsonElement;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.Setup;
import com.dtteam.dynamictrees.api.registry.RegistryHandler;
import com.dtteam.dynamictrees.api.resource.loading.StagedApplierResourceLoader.ApplierStage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * Croptopia trees (tree pack trees_croptopia): fruit trees, banana and date palms, coconuts, dragon fruit and cinnamon.
 * Everything registered here is named nekorodynamictrees:croptopia_<name>. Based on Dynamic Trees for Croptopia by
 * Max Hyper and Groupix05 and on Dynamic Trees Addon Lib (both MIT). Only set up when Croptopia is loaded.
 */
public final class Croptopia {
    private Croptopia() { }

    public static ResourceLocation id(String path) {
        return NekoroDynamicTrees.id("croptopia_" + path);
    }

    /** Young banana plant that grows beside a banana tree; picking it gives a banana seed. */
    public static Supplier<Block> BANANA_SUCKER;

    public static void register() {
        BANANA_SUCKER = RegistryHandler.addBlock(id("banana_sucker"),
                () -> new BananaSuckerBlock(Block.Properties.of().mapColor(MapColor.PLANT).sound(SoundType.GRASS)));
        CommonVoxelShapes.SHAPES.put(id("dragon_fruit_cactus").toString(), Shapes.box(0.375, 0, 0.375, 0.625, 0.5, 0.625));
        CommonVoxelShapes.SHAPES.put(id("banana_sapling").toString(), Shapes.box(0.375, 0, 0.375, 0.625, 0.9375, 0.625));
        Setup.entries(GenFeature.REGISTRY, registry -> {
            registry.register(new PlantSuckerGenFeature(id("plant_suckers")));
            registry.register(new BananaFruitGenFeature(id("banana_fruit")));
            registry.register(new DragonFruitFruitGenFeature(id("dragon_fruit_fruit")));
        });
        Setup.types(Species.REGISTRY, species -> {
            species.registerType(id("fruit_log"), FruitLogSpecies.TYPE);
            species.registerType(id("generates_on_extra_soil"), GenOnExtraSoilSpecies.TYPE);
        });
        Setup.types(LeavesProperties.REGISTRY, r -> r.registerType(id("dragon_fruit"), DragonFruitLeavesProperties.TYPE));
        Setup.types(Fruit.REGISTRY, r -> r.registerType(id("offset_down"), OffsetFruit.TYPE));
        Setup.types(Pod.REGISTRY, r -> r.registerType(id("palm"), PalmPod.TYPE));
        Setup.appliers(Croptopia::registerAppliers);
        Setup.cutout(() -> BANANA_SUCKER.get(), false);
        // Croptopia's own fruit trees are off; world_gen/default.json places these in the biomes Croptopia's tags name
        Setup.pack(PackType.SERVER_DATA, "croptopia_trees", "Croptopia");
        for (String tree : List.of("almond", "apple", "apricot", "avocado", "banana", "cashew", "cherry", "cinnamon", "coconut",
                "date", "dragonfruit", "fig", "grapefruit", "kumquat", "lemon", "lime", "mango", "nectarine",
                "nutmeg", "orange", "peach", "pear", "pecan", "persimmon", "plum", "starfruit", "walnut")) {
            Setup.removeFeatures("croptopia:" + tree + "_tree_placed");
        }
    }

    /** JSON properties of the cinnamon tree and of trees that also grow on other soils in world generation. */
    @SuppressWarnings("unchecked")
    private static void registerAppliers(ApplierStage stage, PropertyAppliers<?, ?> appliers, String identifier) {
        if ((stage == ApplierStage.RELOAD || stage == ApplierStage.GATHER_DATA) && "species".equals(identifier)) {
            ((PropertyAppliers<Species, JsonElement>) appliers)
                    .register("extra_soil_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setExtraSoil)
                    .register("soil_replacement_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setSoilReplacement)
                    .register("log_drop_item", FruitLogSpecies.class, Item.class, FruitLogSpecies::setDropItem)
                    .register("log_drop_item_multiplier", FruitLogSpecies.class, Float.class, FruitLogSpecies::setItemMultiplier)
                    .register("log_drop_fake_log", FruitLogSpecies.class, Item.class, FruitLogSpecies::setFakeLog)
                    .register("log_drop_fake_log_multiplier", FruitLogSpecies.class, Float.class, FruitLogSpecies::setFakeLogMultiplier);
        }
    }
}
