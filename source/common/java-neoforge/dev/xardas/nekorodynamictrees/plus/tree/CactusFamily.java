package dev.xardas.nekorodynamictrees.plus.tree;

import dev.xardas.nekorodynamictrees.plus.Plus;
import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.tree.family.Family;

import dev.xardas.nekorodynamictrees.plus.block.CactusBranchBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class CactusFamily extends Family {
   public static final EntryType<Family> TYPE = TypedRegistry.newType(CactusFamily::new);
   public static final String BRANCH_BOTTOM = "branch_bottom";

   public CactusFamily(ResourceLocation registryName) {
      super(registryName);
   }

   public Properties getDefaultBranchProperties() {
      return super.getDefaultBranchProperties().sound(SoundType.WOOL).mapColor(MapColor.PLANT);
   }

   protected BranchBlock createBranchBlock(ResourceLocation name) {
      return new CactusBranchBlock(name, this.getProperties());
   }

   public int getPrimaryThickness() {
      return 5;
   }

   public int getSecondaryThickness() {
      return 4;
   }

   public ResourceLocation getBranchLoader() {
      return Plus.CACTUS;
   }
}
