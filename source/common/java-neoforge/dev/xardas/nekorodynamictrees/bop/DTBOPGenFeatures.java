// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;
import net.minecraft.resources.ResourceLocation;

public class DTBOPGenFeatures {
   public static final GenFeature ALT_LEAVES = new AlternativeLeavesGenFeature(BOP.id("alt_leaves"));
   public static final GenFeature EXTRA_FLARE_BOTTOM = new ExtraBottomFlareGenFeature(BOP.id("extra_bottom_flare"));

   public static void register(Registry<GenFeature> registry) {
      registry.registerAll(new GenFeature[]{EXTRA_FLARE_BOTTOM});
   }
}
