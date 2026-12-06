// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.RegistryHandler;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.sapling.DynamicSaplingBlock;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class GlowshroomSpecies extends HugeMushroomSpecies {
   public static final EntryType<Species> TYPE = createDefaultMushroomType(GlowshroomSpecies::new);

   public GlowshroomSpecies(ResourceLocation name, Family family, CapProperties capProperties) {
      super(name, family, capProperties);
   }

   public Species generateSapling() {
      return (Species)(this.shouldGenerateSapling() && this.saplingBlock == null
         ? this.setSapling(RegistryHandler.addBlock(this.getSaplingRegName(), () -> new DynamicSaplingBlock(this) {
               public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
                  return 6;
               }
            }))
         : this);
   }
}
