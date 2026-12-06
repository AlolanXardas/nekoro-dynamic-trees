// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.systems.genfeature.BiomePredicateGenFeature;
import com.dtteam.dynamictrees.systems.genfeature.GenFeature;

public class DTBWGGenFeatures {
   public static final GenFeature BIG_BOTTOM_FLARE = new BigBottomFlareGenFeature(BWG.id("big_bottom_flare"));
   public static final GenFeature EXTRA_BOTTOM_FLARE = new ExtraBottomFlareGenFeature(BWG.id("extra_bottom_flare"));
   public static final GenFeature BRANCH_SPROUTS = new BranchSproutsGenFeature(BWG.id("branch_sprouts"));
   public static final GenFeature BIOME_PREDICATE_2 = new BiomePredicateGenFeature(BWG.id("biome_predicate"));
   public static final GenFeature SYTHIAN_TOPPER = new SythianTopperGenFeature(BWG.id("sythian_topper"));
   public static final GenFeature ALTERNATIVE_BRANCH = new AlternativeBranchGenFeature(BWG.id("alt_branch"));
   public static final GenFeature LUSH_VINES = new LushVinesGenFeature(BWG.id("lush_vines"));
   public static final GenFeature ALT_LEAVES_HEIGHT_LIMIT = new AlternativeLeavesWithHeightLimitGenFeature(
      BWG.id("alt_leaves_with_heigth_limit")
   );

   public static void register(Registry<GenFeature> registry) {
      registry.registerAll(
         new GenFeature[]{
            BIG_BOTTOM_FLARE,
            EXTRA_BOTTOM_FLARE,
            BRANCH_SPROUTS,
            BIOME_PREDICATE_2,
            SYTHIAN_TOPPER,
            ALTERNATIVE_BRANCH,
            LUSH_VINES,
            ALT_LEAVES_HEIGHT_LIMIT
         }
      );
   }
}
