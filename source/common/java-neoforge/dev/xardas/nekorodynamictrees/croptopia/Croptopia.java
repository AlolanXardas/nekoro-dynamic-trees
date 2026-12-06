package dev.xardas.nekorodynamictrees.croptopia;

import java.util.function.Supplier;

import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.deserialization.PropertyAppliers;
import com.dtteam.dynamictrees.event.ApplierRegistryEvent;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.tree.species.Species;
import com.google.gson.JsonElement;

import dev.xardas.nekorodynamictrees.BuiltInPacks;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredRegister;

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

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, NekoroDynamicTrees.MOD_ID);
    /** Young banana plant that grows beside a banana tree; picking it gives a banana seed. */
    public static final Supplier<Block> BANANA_SUCKER = BLOCKS.register("croptopia_banana_sucker",
            () -> new BananaSuckerBlock(Block.Properties.of().mapColor(MapColor.PLANT).sound(SoundType.GRASS)));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        CommonVoxelShapes.SHAPES.put(id("dragon_fruit_cactus").toString(), Shapes.box(0.375, 0, 0.375, 0.625, 0.5, 0.625));
        CommonVoxelShapes.SHAPES.put(id("banana_sapling").toString(), Shapes.box(0.375, 0, 0.375, 0.625, 0.9375, 0.625));
        bus.addListener(Croptopia::registerKits);
        bus.addListener(Croptopia::registerTypes);
        bus.addListener(Croptopia::registerAppliers);
        // Croptopia's own fruit trees are off; world_gen/default.json places these in the biomes Croptopia's tags name
        BuiltInPacks.add(bus, PackType.SERVER_DATA, "croptopia_trees", "Croptopia");
        if (FMLEnvironment.dist == Dist.CLIENT) {
            CroptopiaClient.register(bus);
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerKits(RegistryEvent<?> event) {
        if (event.isEntryOfType(GenFeature.class)) {
            var registry = ((RegistryEvent<GenFeature>) event).getRegistry();
            registry.register(new PlantSuckerGenFeature(id("plant_suckers")));
            registry.register(new BananaFruitGenFeature(id("banana_fruit")));
            registry.register(new DragonFruitFruitGenFeature(id("dragon_fruit_fruit")));
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(Species.class)) {
            TypeRegistryEvent<Species> species = (TypeRegistryEvent<Species>) event;
            species.registerType(id("fruit_log"), FruitLogSpecies.TYPE);
            species.registerType(id("generates_on_extra_soil"), GenOnExtraSoilSpecies.TYPE);
        } else if (event.isEntryOfType(LeavesProperties.class)) {
            ((TypeRegistryEvent<LeavesProperties>) event).registerType(id("dragon_fruit"), DragonFruitLeavesProperties.TYPE);
        } else if (event.isEntryOfType(Fruit.class)) {
            ((TypeRegistryEvent<Fruit>) event).registerType(id("offset_down"), OffsetFruit.TYPE);
        } else if (event.isEntryOfType(Pod.class)) {
            ((TypeRegistryEvent<Pod>) event).registerType(id("palm"), PalmPod.TYPE);
        }
    }

    /** JSON properties of the cinnamon tree and of trees that also grow on other soils in world generation. */
    @SuppressWarnings("unchecked")
    private static void registerAppliers(ApplierRegistryEvent<?, ?> event) {
        if ((event instanceof ApplierRegistryEvent.Reload<?, ?> || event instanceof ApplierRegistryEvent.GatherData<?, ?>)
                && "species".equals(event.getIdentifier())) {
            ((PropertyAppliers<Species, JsonElement>) event.getAppliers())
                    .register("extra_soil_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setExtraSoil)
                    .register("soil_replacement_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setSoilReplacement)
                    .register("log_drop_item", FruitLogSpecies.class, Item.class, FruitLogSpecies::setDropItem)
                    .register("log_drop_item_multiplier", FruitLogSpecies.class, Float.class, FruitLogSpecies::setItemMultiplier)
                    .register("log_drop_fake_log", FruitLogSpecies.class, Item.class, FruitLogSpecies::setFakeLog)
                    .register("log_drop_fake_log_multiplier", FruitLogSpecies.class, Float.class, FruitLogSpecies::setFakeLogMultiplier);
        }
    }
}
