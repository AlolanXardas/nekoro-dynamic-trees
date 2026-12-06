package dev.xardas.nekorodynamictrees.plus.items;

import com.dtteam.dynamictrees.item.Seed;
import com.dtteam.dynamictrees.tree.species.Species;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

/** A seed that can be eaten (saguaro fruit); java-fabric has a class of the same name without the cactus check. */
public class FoodSeed extends Seed {
   public static final FoodProperties SAGUARO_FRUIT = new Builder().nutrition(2).saturationModifier(0.2F).build();

   public FoodSeed(Species species) {
      super(species, new Properties().food(SAGUARO_FRUIT));
   }

   public boolean canBeHurtBy(ItemStack stack, DamageSource source) {
      return source.is(DamageTypes.CACTUS) ? false : super.canBeHurtBy(stack, source);
   }
}
