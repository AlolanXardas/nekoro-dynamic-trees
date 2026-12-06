package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.cell.CellKit;
import com.dtteam.dynamictrees.block.CommonVoxelShapes;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import com.dtteam.dynamictrees.systems.growthlogic.GrowthLogicKit;
import com.dtteam.dynamictrees.tree.species.Species;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.Setup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Biomes O' Plenty trees (tree packs trees_bop, and trees_bop_plus for the glowshrooms and toadstools with Dynamic
 * Trees Plus). Everything registered here is named nekorodynamictrees:bop_<name>. Based on Dynamic Trees for Biomes
 * O' Plenty by mangoose and Max Hyper (MIT). Only set up when Biomes O' Plenty is loaded.
 */
public final class BOP {
    private BOP() { }

    public static ResourceLocation id(String path) {
        return NekoroDynamicTrees.id("bop_" + path);
    }

    private static final VoxelShape GLOWSHROOM_AGE0 = Shapes.create(0, 0, 0, 1, 0.75, 1);
    private static final VoxelShape TOADSTOOL_AGE0 = Shapes.create(0.125, 0, 0.125, 0.875, 1, 0.875);
    private static final VoxelShape ROUND_SHORT_MUSHROOM = Shapes.or(CommonVoxelShapes.SAPLING_TRUNK, Block.box(5, 3, 5, 11, 7, 11));
    private static final VoxelShape TOADSTOOL = Shapes.or(CommonVoxelShapes.SAPLING_TRUNK, Block.box(5.5, 3, 5.5, 10.5, 10, 10.5));

    public static void register() {
        CommonVoxelShapes.SHAPES.put(id("glowshroom_age0").toString(), GLOWSHROOM_AGE0);
        CommonVoxelShapes.SHAPES.put(id("toadstool_age0").toString(), TOADSTOOL_AGE0);
        CommonVoxelShapes.SHAPES.put(id("round_short_mushroom").toString(), ROUND_SHORT_MUSHROOM);
        CommonVoxelShapes.SHAPES.put(id("toadstool").toString(), TOADSTOOL);
        Setup.entries(GenFeature.REGISTRY, DTBOPGenFeatures::register);
        Setup.entries(CellKit.REGISTRY, DTBOPCellKits::register);
        Setup.entries(GrowthLogicKit.REGISTRY, DTBOPGrowthLogicKits::register);
        Setup.types(LeavesProperties.REGISTRY, r -> r.registerType(id("cobweb"), CobwebLeavesProperties.TYPE));
        Setup.types(Species.REGISTRY, species -> {
            species.registerType(id("twiglet"), TwigletSpecies.TYPE);
            species.registerType(id("poplar"), PoplarSpecies.TYPE);
            species.registerType(id("cypress"), CypressSpecies.TYPE);
            species.registerType(id("generates_on_stone"), GenOnStoneSpecies.TYPE);
        });
        Setup.afterTrees(BOP::extraLeaves);
        // ring textures on the cut ends of thick BOP branches
        Setup.pack(PackType.CLIENT_RESOURCES, "bop_branch_rings", "BOP");
    }

    /** Flowering oak leaves belong to the oak trees, cobweb leaves to infested trees (as in the original addon). */
    private static void extraLeaves() {
        Species floweringOak = Species.REGISTRY.get(id("flowering_oak"));
        Species floweringAppleOak = Species.REGISTRY.get(id("flowering_apple_oak"));
        Species infested = Species.REGISTRY.get(id("infested"));
        LeavesProperties floweringLeaves = LeavesProperties.REGISTRY.get(id("flowering_oak"));
        if (floweringOak.isValid() && floweringLeaves.isValid()) {
            floweringLeaves.setFamily(floweringOak.getFamily());
            floweringOak.addValidLeafBlocks(floweringLeaves);
        }
        if (floweringAppleOak.isValid() && floweringLeaves.isValid()) {
            floweringAppleOak.addValidLeafBlocks(floweringLeaves);
        }
        if (infested.isValid()) {
            infested.addValidLeafBlocks(LeavesProperties.REGISTRY.get(id("silk")));
        }
    }
}
