package dev.xardas.nekorodynamictrees.bwg;

import java.util.function.Supplier;

import com.dtteam.dynamictrees.api.cell.CellKit;
import com.dtteam.dynamictrees.api.registry.RegistryHandler;
import com.dtteam.dynamictrees.systems.BranchConnectables;
import com.dtteam.dynamictrees.deserialization.PropertyAppliers;
import com.dtteam.dynamictrees.event.ApplierRegistryEvent;
import com.dtteam.dynamictrees.event.RegistryEvent;
import com.dtteam.dynamictrees.event.TypeRegistryEvent;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
import com.google.gson.JsonElement;

import dev.corgitaco.ohthetreesyoullgrow.world.level.levelgen.feature.configurations.TreeFromStructureNBTConfig;
import dev.xardas.nekorodynamictrees.BuiltInPacks;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.potionstudios.biomeswevegone.world.level.block.BWGBlocks;

/**
 * Oh The Biomes We've Gone trees (tree packs trees_bwg, and trees_bwg_plus for the huge mushrooms with Dynamic Trees
 * Plus). Everything registered here is named nekorodynamictrees:bwg_<name>, so it never clashes with the trees of
 * other mods. Based on Dynamic Trees BWG by Max Hyper (MIT). Only set up when BWG is loaded.
 */
public final class BWG {
    private BWG() { }

    public static ResourceLocation id(String path) {
        return NekoroDynamicTrees.id("bwg_" + path);
    }

    private static VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
        return Shapes.box(x1 / 16, y1 / 16, z1 / 16, x2 / 16, y2 / 16, z2 / 16);
    }

    private static final VoxelShape MUSHROOM_STEM_LONG = box(7, 0, 7, 9, 10, 9);
    private static final VoxelShape TALL_FLAT_MUSHROOM = Shapes.or(MUSHROOM_STEM_LONG, box(5, 7, 5, 11, 10, 11));
    private static final VoxelShape SHORT_ROUND_MUSHROOM = Shapes.or(CommonVoxelShapes.SAPLING_TRUNK, box(5, 3, 5, 11, 7, 11));

    public static Supplier<DynamicWitchHazelBranch> WITCH_HAZEL_BRANCH;
    public static Supplier<DynamicWitchHazelBranch> SHELF_FUNGI;

    public static void register(IEventBus bus) {
        WITCH_HAZEL_BRANCH = RegistryHandler.addBlock(id("witch_hazel_side_branch"),
                () -> new DynamicWitchHazelBranch(BWGBlocks.WITCH_HAZEL_BRANCH.get()));
        SHELF_FUNGI = RegistryHandler.addBlock(id("shelf_fungi"),
                () -> new DynamicWitchHazelBranch(BWGBlocks.SHELF_FUNGI.get()));
        CommonVoxelShapes.SHAPES.put(id("tall_flat_mushroom").toString(), TALL_FLAT_MUSHROOM);
        CommonVoxelShapes.SHAPES.put(id("short_round_mushroom").toString(), SHORT_ROUND_MUSHROOM);

        bus.addListener(BWG::registerKits);
        bus.addListener(BWG::registerTypes);
        bus.addListener(BWG::registerAppliers);
        bus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(BWG::connectables));
        // ring textures on the cut ends of thick BWG branches
        BuiltInPacks.add(bus, PackType.CLIENT_RESOURCES, "bwg_branch_rings", "BWG");
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BWGClient.register(bus);
        }
        NeoForge.EVENT_BUS.addListener(SideBranchPlaceEventHandler::onPlayerRightClickBlock);
    }

    /** Side branches on witch hazel trunks connect to the trunk they face. */
    private static void connectables() {
        BranchConnectables.makeBlockConnectable(WITCH_HAZEL_BRANCH.get(), (state, level, pos, side) ->
                state.hasProperty(HorizontalDirectionalBlock.FACING) && state.getValue(HorizontalDirectionalBlock.FACING) == side ? 1 : 0);
    }

    @SuppressWarnings("unchecked")
    private static void registerKits(RegistryEvent<?> event) {
        if (event.isEntryOfType(GenFeature.class)) {
            DTBWGGenFeatures.register(((RegistryEvent<GenFeature>) event).getRegistry());
        } else if (event.isEntryOfType(CellKit.class)) {
            DTBWGCellKits.register(((RegistryEvent<CellKit>) event).getRegistry());
        } else if (event.isEntryOfType(GrowthLogicKit.class)) {
            DTBWGGrowthLogicKits.register(((RegistryEvent<GrowthLogicKit>) event).getRegistry());
        } else if (event.isEntryOfType(FeatureCanceller.class)) {
            ((RegistryEvent<FeatureCanceller>) event).getRegistry().register(
                    new BWGTreeFeatureCanceller<>(id("tree"), TreeFromStructureNBTConfig.class));
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerTypes(TypeRegistryEvent<?> event) {
        if (event.isEntryOfType(Species.class)) {
            TypeRegistryEvent<Species> species = (TypeRegistryEvent<Species>) event;
            species.registerType(id("poplar"), PoplarSpecies.TYPE);
            species.registerType(id("twiglet"), TwigletSpecies.TYPE);
            species.registerType(id("generates_underwater"), GenUnderwaterSpecies.TYPE);
            species.registerType(id("generates_on_extra_soil"), GenOnExtraSoilSpecies.TYPE);
            species.registerType(id("mangrove"), MangroveSpecies.TYPE);
            species.registerType(id("lament"), LamentSpecies.TYPE);
        } else if (event.isEntryOfType(Family.class)) {
            TypeRegistryEvent<Family> family = (TypeRegistryEvent<Family>) event;
            family.registerType(id("imbued_log"), ImbuedLogFamily.TYPE);
            family.registerType(id("diagonal_palm"), DiagonalPalmFamily.TYPE);
        }
    }

    /** JSON properties of the BWG species and families, on the lists DT names "species" and "family". */
    @SuppressWarnings("unchecked")
    private static void registerAppliers(ApplierRegistryEvent<?, ?> event) {
        if (!(event instanceof ApplierRegistryEvent.Reload<?, ?> || event instanceof ApplierRegistryEvent.GatherData<?, ?>)) {
            return;
        }
        if ("species".equals(event.getIdentifier())) {
            ((PropertyAppliers<Species, JsonElement>) event.getAppliers())
                    .register("alternative_species", LamentSpecies.class, Species.class, LamentSpecies::setAltSpecies)
                    .register("extra_soil_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setExtraSoil)
                    .register("soil_replacement_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setSoilReplacement);
        } else if ("family".equals(event.getIdentifier())) {
            ((PropertyAppliers<Family, JsonElement>) event.getAppliers())
                    .register("primitive_imbued_log", ImbuedLogFamily.class, Block.class, ImbuedLogFamily::setPrimitiveImbuedLog);
        }
    }
}
