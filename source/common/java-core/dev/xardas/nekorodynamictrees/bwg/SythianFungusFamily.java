// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.api.voxmap.BlockPosBounds;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.family.NetherFungusFamily;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class SythianFungusFamily extends NetherFungusFamily {
   public static final EntryType<Family> TYPE = TypedRegistry.newType(SythianFungusFamily::new);

   public SythianFungusFamily(ResourceLocation name) {
      super(name);
   }

   public BlockPosBounds expandLeavesBlockBounds(BlockPosBounds bounds) {
      return bounds.expand(2).shrink(Direction.DOWN, 1);
   }
}
