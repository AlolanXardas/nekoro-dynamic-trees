// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.systems.nodemapper.NetVolumeNode.Volume;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.tree.species.Species.LogsAndSticks;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import dev.xardas.nekorodynamictrees.plus.tree.HugeMushroomSpecies;
import net.minecraft.resources.ResourceLocation;

public class WoodyHugeMushroomSpecies extends HugeMushroomSpecies {
   public static final EntryType<Species> TYPE = createDefaultMushroomType(WoodyHugeMushroomSpecies::new);

   public WoodyHugeMushroomSpecies(ResourceLocation name, Family family, CapProperties capProperties) {
      super(name, family, capProperties);
   }

   public LogsAndSticks getLogsAndSticks(Volume volume, boolean silkTouch, int fortuneLevel) {
      return super.getLogsAndSticks(volume, true, fortuneLevel);
   }
}
