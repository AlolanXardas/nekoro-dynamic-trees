package dev.xardas.nekorodynamictrees.plus.model.loader;

import com.dtteam.dynamictrees.model.geometry.BranchBlockModelGeometry;
import com.dtteam.dynamictrees.model.loader.BranchBlockModelLoader;
import dev.xardas.nekorodynamictrees.plus.model.geometry.CactusBranchBlockModelGeometry;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CactusBlockModelLoader extends BranchBlockModelLoader {
   protected BranchBlockModelGeometry getModelGeometry(ResourceLocation barkResLoc, ResourceLocation ringsResLoc, @Nullable ResourceLocation familyResLoc) {
      return new CactusBranchBlockModelGeometry(barkResLoc, ringsResLoc);
   }
}
