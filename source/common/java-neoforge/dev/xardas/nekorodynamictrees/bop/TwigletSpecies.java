// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.systems.nodemapper.NetVolumeNode.Volume;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.tree.species.Species.LogsAndSticks;
import net.minecraft.resources.ResourceLocation;

public class TwigletSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(TwigletSpecies::new);

   public TwigletSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
      this.setBasicGrowingParameters(0.3F, 2.5F, 1, 2, 1.0F);
   }

   public void processVolume(Volume volume) {
      volume.addVolume(4096);
      super.processVolume(volume);
   }

   public LogsAndSticks getLogsAndSticks(Volume volume, boolean silkTouch, int fortuneLevel) {
      Volume modifiedVolume = new Volume(volume.getRawVolumesArray());
      modifiedVolume.addVolume(4096);
      return super.getLogsAndSticks(modifiedVolume, silkTouch, fortuneLevel);
   }
}
