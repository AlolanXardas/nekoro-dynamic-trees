// Ported from Dynamic Trees for Biomes O' Plenty by mangoose and Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bop;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import dev.xardas.nekorodynamictrees.plus.block.mushroom.CapProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class GlowShroomCapProperties extends CapProperties {
   public static final EntryType<CapProperties> TYPE = TypedRegistry.newType(GlowShroomCapProperties::new);

   public GlowShroomCapProperties(ResourceLocation registryName) {
      super(registryName);
   }

   public Properties getDefaultBlockProperties() {
      return super.getDefaultBlockProperties().emissiveRendering((a, b, c) -> true).hasPostProcess((a, b, c) -> true);
   }
}
