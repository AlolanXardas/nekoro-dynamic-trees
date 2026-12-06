package dev.xardas.nekorodynamictrees.plus.model.geometry;

import com.dtteam.dynamictrees.model.geometry.BranchBlockModelGeometry;
import dev.xardas.nekorodynamictrees.plus.model.baked.CactusBranchBlockBakedModel;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;

@OnlyIn(Dist.CLIENT)
public class CactusBranchBlockModelGeometry extends BranchBlockModelGeometry {
   public CactusBranchBlockModelGeometry(ResourceLocation barkTextureLocation, ResourceLocation ringsTextureLocation) {
      super(barkTextureLocation, ringsTextureLocation, null, false);
   }

   public BakedModel bake(
      IGeometryBakingContext context,
      ModelBaker modelBaker,
      Function<Material, TextureAtlasSprite> spriteGetter,
      ModelState modelState,
      ItemOverrides itemOverrides
   ) {
      return new CactusBranchBlockBakedModel(this.barkTextureLocation, this.ringsTextureLocation, spriteGetter);
   }
}
