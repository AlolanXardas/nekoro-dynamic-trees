package dev.xardas.nekorodynamictrees.plus.data;

import com.dtteam.dynamictrees.data.Generator;
import com.dtteam.dynamictrees.data.DTDataProvider.BlockState;
import com.dtteam.dynamictrees.data.Generator.Dependencies;
import com.dtteam.dynamictrees.data.Generator.DependencyKey;
import com.dtteam.dynamictrees.data.provider.DTBlockStateProvider;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.DynamicCapCenterBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile.ExistingModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder.PartBuilder;

public class CapCenterStateGenerator implements Generator<BlockState, CapProperties> {
   public static final DependencyKey<DynamicCapCenterBlock> CAP_CENTER = new DependencyKey("cap_center");
   public static final DependencyKey<Block> PRIMITIVE_CAP = new DependencyKey("primitive_cap");

   public void generate(BlockState prov, CapProperties input, Dependencies dependencies) {
      if (prov instanceof DTBlockStateProvider provider) {
         ResourceLocation textureOutLocation = provider.block(BuiltInRegistries.BLOCK.getKey((Block)dependencies.get(PRIMITIVE_CAP)));
         ResourceLocation textureInLocation = ResourceLocation.parse("block/mushroom_block_inside");
         ResourceLocation outLocation = textureOutLocation;
         ResourceLocation inLocation = textureInLocation;
         if (input.shouldGenerateFaceModels()) {
            outLocation = provider.models().modLoc(input.getCapFaceModelName());
            inLocation = provider.models().modLoc(input.getCapInsideFaceModelName());
         }

         ExistingModelFile outFaceModel = provider.models().getExistingFile(input.getModelPath("outside_face").orElse(outLocation));
         ExistingModelFile inFaceModel = provider.models().getExistingFile(input.getModelPath("inside_face").orElse(inLocation));
         BlockModelBuilder ageZeroModel = (BlockModelBuilder)((BlockModelBuilder)provider.models().getBuilder(input.getCapCenterAgeZeroModelName()))
            .parent(provider.models().getExistingFile(input.getCapCenterAgeZeroModelParent()));
         input.addCapCenterAgeZeroTextures(ageZeroModel::texture, textureOutLocation, textureInLocation);
         Integer[] notZeroAges = new Integer[8];

         for (int i = 1; i <= 8; i++) {
            notZeroAges[i - 1] = i;
         }

         ((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)provider.getMultipartBuilder(
                                    (Block)dependencies.get(CAP_CENTER)
                                 )
                                 .part()
                                 .modelFile(ageZeroModel)
                                 .addModel())
                              .condition(DynamicCapCenterBlock.AGE, new Integer[]{0})
                              .end()
                              .part()
                              .modelFile(outFaceModel)
                              .rotationX(270)
                              .uvLock(true)
                              .addModel())
                           .condition(DynamicCapCenterBlock.AGE, notZeroAges)
                           .end()
                           .part()
                           .modelFile(inFaceModel)
                           .addModel())
                        .condition(DynamicCapCenterBlock.AGE, notZeroAges)
                        .end()
                        .part()
                        .modelFile(inFaceModel)
                        .rotationY(90)
                        .addModel())
                     .condition(DynamicCapCenterBlock.AGE, notZeroAges)
                     .end()
                     .part()
                     .modelFile(inFaceModel)
                     .rotationY(180)
                     .addModel())
                  .condition(DynamicCapCenterBlock.AGE, notZeroAges)
                  .end()
                  .part()
                  .modelFile(inFaceModel)
                  .rotationY(270)
                  .addModel())
               .condition(DynamicCapCenterBlock.AGE, notZeroAges)
               .end()
               .part()
               .modelFile(inFaceModel)
               .rotationX(90)
               .addModel())
            .condition(DynamicCapCenterBlock.AGE, notZeroAges)
            .end();
      }
   }

   public Dependencies gatherDependencies(CapProperties input) {
      return new Dependencies().append(CAP_CENTER, input.getDynamicCapCenterBlock()).append(PRIMITIVE_CAP, input.getPrimitiveCapBlock());
   }
}
