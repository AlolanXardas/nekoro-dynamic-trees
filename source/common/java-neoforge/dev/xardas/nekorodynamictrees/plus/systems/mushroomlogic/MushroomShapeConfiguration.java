package dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic;

import com.dtteam.dynamictrees.api.configuration.Configuration;
import com.dtteam.dynamictrees.api.configuration.TemplateRegistry;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.context.MushroomCapContext;
import dev.xardas.nekorodynamictrees.plus.systems.mushroomlogic.shapekits.MushroomShapeKit;
import java.util.List;
import net.minecraft.core.BlockPos;

public final class MushroomShapeConfiguration extends Configuration<MushroomShapeConfiguration, MushroomShapeKit> {
   public static final TemplateRegistry<MushroomShapeConfiguration> TEMPLATES = new TemplateRegistry();

   public MushroomShapeConfiguration(MushroomShapeKit configurable) {
      super(configurable);
   }

   public MushroomShapeKit getShapeKit() {
      return (MushroomShapeKit)this.configurable;
   }

   public MushroomShapeConfiguration copy() {
      MushroomShapeConfiguration duplicateShapeKit = new MushroomShapeConfiguration((MushroomShapeKit)this.configurable);
      duplicateShapeKit.properties.putAll(this.properties);
      return duplicateShapeKit;
   }

   public static MushroomShapeConfiguration getDefault() {
      return (MushroomShapeConfiguration)MushroomShapeKit.NULL.getDefaultConfiguration();
   }

   public int getMaxCapAge() {
      return ((MushroomShapeKit)this.configurable).getMaxCapAge(this);
   }

   public float getChanceToAge() {
      return ((MushroomShapeKit)this.configurable).getChanceToAge(this);
   }

   public void generateMushroomCap(MushroomCapContext context) {
      ((MushroomShapeKit)this.configurable).generateMushroomCap(this, context);
   }

   public void clearMushroomCap(MushroomCapContext context) {
      ((MushroomShapeKit)this.configurable).clearMushroomCap(this, context);
   }

   public List<BlockPos> getShapeCluster(MushroomCapContext context) {
      return ((MushroomShapeKit)this.configurable).getShapeCluster(this, context);
   }
}
