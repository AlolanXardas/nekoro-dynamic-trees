package dev.xardas.nekorodynamictrees.plus.data;

import com.dtteam.dynamictrees.data.Generator;
import com.dtteam.dynamictrees.data.DTDataProvider.BlockState;
import com.dtteam.dynamictrees.data.Generator.Dependencies;
import com.dtteam.dynamictrees.data.Generator.DependencyKey;
import com.dtteam.dynamictrees.data.provider.DTBlockStateProvider;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder.PartBuilder;

public class CapStateGenerator implements Generator<BlockState, CapProperties> {
   public static final DependencyKey<DynamicCapBlock> CAP = new DependencyKey("cap");
   public static final DependencyKey<Block> PRIMITIVE_CAP = new DependencyKey("primitive_cap");

   public void generate(BlockState prov, CapProperties input, Dependencies dependencies) {
      if (prov instanceof DTBlockStateProvider provider) {
         ResourceLocation outLocation = provider.block(BuiltInRegistries.BLOCK.getKey((Block)dependencies.get(PRIMITIVE_CAP)));
         ResourceLocation inLocation = ResourceLocation.parse("block/mushroom_block_inside");
         ModelFile outFaceModel;
         ModelFile inFaceModel;
         if (input.shouldGenerateFaceModels()) {
            BlockModelBuilder outFaceBuilder = (BlockModelBuilder)((BlockModelBuilder)provider.models().getBuilder(input.getCapFaceModelName()))
               .parent(provider.models().getExistingFile(input.getFaceModelParent()));
            input.addCapFaceTextures(outFaceBuilder::texture, outLocation, false);
            outFaceModel = outFaceBuilder;
            BlockModelBuilder inFaceBuilder = (BlockModelBuilder)((BlockModelBuilder)provider.models().getBuilder(input.getCapInsideFaceModelName()))
               .parent(provider.models().getExistingFile(input.getFaceModelParent()));
            input.addCapFaceTextures(inFaceBuilder::texture, inLocation, true);
            inFaceModel = inFaceBuilder;
         } else {
            outFaceModel = provider.models().getExistingFile(input.getModelPath("outside_face").orElse(outLocation));
            inFaceModel = provider.models().getExistingFile(input.getModelPath("inside_face").orElse(inLocation));
         }

         ((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)provider.getMultipartBuilder(
                                                   (Block)dependencies.get(CAP)
                                                )
                                                .part()
                                                .modelFile(outFaceModel)
                                                .uvLock(true)
                                                .addModel())
                                             .condition(DynamicCapBlock.NORTH, new Boolean[]{true})
                                             .end()
                                             .part()
                                             .modelFile(inFaceModel)
                                             .addModel())
                                          .condition(DynamicCapBlock.NORTH, new Boolean[]{false})
                                          .end()
                                          .part()
                                          .modelFile(outFaceModel)
                                          .rotationY(90)
                                          .uvLock(true)
                                          .addModel())
                                       .condition(DynamicCapBlock.EAST, new Boolean[]{true})
                                       .end()
                                       .part()
                                       .modelFile(inFaceModel)
                                       .rotationY(90)
                                       .addModel())
                                    .condition(DynamicCapBlock.EAST, new Boolean[]{false})
                                    .end()
                                    .part()
                                    .modelFile(outFaceModel)
                                    .rotationY(180)
                                    .uvLock(true)
                                    .addModel())
                                 .condition(DynamicCapBlock.SOUTH, new Boolean[]{true})
                                 .end()
                                 .part()
                                 .modelFile(inFaceModel)
                                 .rotationY(180)
                                 .addModel())
                              .condition(DynamicCapBlock.SOUTH, new Boolean[]{false})
                              .end()
                              .part()
                              .modelFile(outFaceModel)
                              .rotationY(270)
                              .uvLock(true)
                              .addModel())
                           .condition(DynamicCapBlock.WEST, new Boolean[]{true})
                           .end()
                           .part()
                           .modelFile(inFaceModel)
                           .rotationY(270)
                           .addModel())
                        .condition(DynamicCapBlock.WEST, new Boolean[]{false})
                        .end()
                        .part()
                        .modelFile(outFaceModel)
                        .rotationX(270)
                        .uvLock(true)
                        .addModel())
                     .condition(DynamicCapBlock.UP, new Boolean[]{true})
                     .end()
                     .part()
                     .modelFile(inFaceModel)
                     .rotationX(270)
                     .addModel())
                  .condition(DynamicCapBlock.UP, new Boolean[]{false})
                  .end()
                  .part()
                  .modelFile(outFaceModel)
                  .rotationX(90)
                  .uvLock(true)
                  .addModel())
               .condition(DynamicCapBlock.DOWN, new Boolean[]{true})
               .end()
               .part()
               .modelFile(inFaceModel)
               .rotationX(90)
               .addModel())
            .condition(DynamicCapBlock.DOWN, new Boolean[]{false})
            .end();
      }
   }

   public Dependencies gatherDependencies(CapProperties input) {
      return new Dependencies().append(CAP, input.getDynamicCapBlock()).append(PRIMITIVE_CAP, input.getPrimitiveCapBlock());
   }
}
