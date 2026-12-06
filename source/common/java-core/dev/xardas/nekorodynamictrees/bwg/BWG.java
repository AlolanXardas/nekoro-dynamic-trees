package dev.xardas.nekorodynamictrees.bwg;

import java.util.function.Supplier;

import com.dtteam.dynamictrees.api.cell.CellKit;
import com.dtteam.dynamictrees.api.registry.RegistryHandler;
import com.dtteam.dynamictrees.systems.BranchConnectables;
import com.dtteam.dynamictrees.deserialization.PropertyAppliers;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.api.worldgen.FeatureCanceller;
import com.google.gson.JsonElement;

import dev.corgitaco.ohthetreesyoullgrow.world.level.levelgen.feature.configurations.TreeFromStructureNBTConfig;
import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.Setup;
import com.dtteam.dynamictrees.api.resource.loading.StagedApplierResourceLoader.ApplierStage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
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

    public static void register() {
        WITCH_HAZEL_BRANCH = RegistryHandler.addBlock(id("witch_hazel_side_branch"),
                () -> new DynamicWitchHazelBranch(BWGBlocks.WITCH_HAZEL_BRANCH.get()));
        SHELF_FUNGI = RegistryHandler.addBlock(id("shelf_fungi"),
                () -> new DynamicWitchHazelBranch(BWGBlocks.SHELF_FUNGI.get()));
        CommonVoxelShapes.SHAPES.put(id("tall_flat_mushroom").toString(), TALL_FLAT_MUSHROOM);
        CommonVoxelShapes.SHAPES.put(id("short_round_mushroom").toString(), SHORT_ROUND_MUSHROOM);

        Setup.entries(GenFeature.REGISTRY, DTBWGGenFeatures::register);
        Setup.entries(CellKit.REGISTRY, DTBWGCellKits::register);
        Setup.entries(GrowthLogicKit.REGISTRY, DTBWGGrowthLogicKits::register);
        Setup.entries(FeatureCanceller.REGISTRY, r -> r.register(
                new BWGTreeFeatureCanceller<>(id("tree"), TreeFromStructureNBTConfig.class)));
        Setup.types(Species.REGISTRY, species -> {
            species.registerType(id("poplar"), PoplarSpecies.TYPE);
            species.registerType(id("twiglet"), TwigletSpecies.TYPE);
            species.registerType(id("generates_underwater"), GenUnderwaterSpecies.TYPE);
            species.registerType(id("generates_on_extra_soil"), GenOnExtraSoilSpecies.TYPE);
            species.registerType(id("mangrove"), MangroveSpecies.TYPE);
            species.registerType(id("lament"), LamentSpecies.TYPE);
        });
        Setup.types(Family.REGISTRY, family -> {
            family.registerType(id("imbued_log"), ImbuedLogFamily.TYPE);
            family.registerType(id("diagonal_palm"), DiagonalPalmFamily.TYPE);
        });
        Setup.appliers(BWG::registerAppliers);
        Setup.common(BWG::connectables);
        Setup.cutout(() -> WITCH_HAZEL_BRANCH.get(), true);
        // ring textures on the cut ends of thick BWG branches
        Setup.pack(PackType.CLIENT_RESOURCES, "bwg_branch_rings", "BWG");
    }

    /** Side branches on witch hazel trunks connect to the trunk they face. */
    private static void connectables() {
        BranchConnectables.makeBlockConnectable(WITCH_HAZEL_BRANCH.get(), (state, level, pos, side) ->
                state.hasProperty(HorizontalDirectionalBlock.FACING) && state.getValue(HorizontalDirectionalBlock.FACING) == side ? 1 : 0);
    }

    /** JSON properties of the BWG species and families, on the lists DT names "species" and "family". */
    @SuppressWarnings("unchecked")
    private static void registerAppliers(ApplierStage stage, PropertyAppliers<?, ?> appliers, String identifier) {
        if (stage != ApplierStage.RELOAD && stage != ApplierStage.GATHER_DATA) {
            return;
        }
        if ("species".equals(identifier)) {
            ((PropertyAppliers<Species, JsonElement>) appliers)
                    .register("alternative_species", LamentSpecies.class, Species.class, LamentSpecies::setAltSpecies)
                    .register("extra_soil_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setExtraSoil)
                    .register("soil_replacement_for_worldgen", GenOnExtraSoilSpecies.class, Block.class, GenOnExtraSoilSpecies::setSoilReplacement);
        } else if ("family".equals(identifier)) {
            ((PropertyAppliers<Family, JsonElement>) appliers)
                    .register("primitive_imbued_log", ImbuedLogFamily.class, Block.class, ImbuedLogFamily::setPrimitiveImbuedLog);
        }
    }
}
