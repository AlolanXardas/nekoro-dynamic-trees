// Ported from Dynamic Trees Addon Lib by the Dynamic Trees team (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.croptopia;

import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;
import com.dtteam.dynamictrees.systems.nodemapper.NetVolumeNode.Volume;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.tree.species.Species;
import com.dtteam.dynamictrees.tree.species.Species.LogsAndSticks;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

public class FruitLogSpecies extends Species {
   public static final EntryType<Species> TYPE = createDefaultType(FruitLogSpecies::new);
   private Item dropItem = null;
   private float item_multiplier = 1.0F;
   private float fake_log_multiplier = 1.0F;
   private Item fakeLog = Items.AIR;

   public FruitLogSpecies(ResourceLocation name, Family family, LeavesProperties leavesProperties) {
      super(name, family, leavesProperties);
   }

   public LogsAndSticks getLogsAndSticks(Volume volume, boolean silkTouch, int fortuneLevel) {
      float volRaw = (float)volume.getRawVolume() / 4096.0F;
      int vol = (int)volRaw;
      float stickVol = volRaw - (float)vol;
      List<ItemStack> drops = new LinkedList<>();
      if (silkTouch) {
         int logVol = vol;

         for (ItemStack logStack = new ItemStack((ItemLike)this.family.getPrimitiveLog().orElse(Blocks.AIR)); logVol > 0; logVol -= logStack.getMaxStackSize()) {
            ItemStack drop = logStack.copy();
            drop.setCount(Math.min(logVol, logStack.getMaxStackSize()));
            drops.add(drop);
         }
      } else {
         if (this.dropItem != Items.AIR) {
            int itemVol = (int)((float)vol * this.item_multiplier);

            for (ItemStack stack = new ItemStack(this.dropItem); itemVol > 0; itemVol -= stack.getMaxStackSize()) {
               ItemStack drop = stack.copy();
               drop.setCount(Math.min(itemVol, stack.getMaxStackSize()));
               drops.add(drop);
            }
         }

         if (this.fakeLog != Items.AIR) {
            int logVol = (int)((float)vol * this.fake_log_multiplier);

            for (ItemStack logStack = new ItemStack(this.fakeLog); logVol > 0; logVol -= logStack.getMaxStackSize()) {
               ItemStack drop = logStack.copy();
               drop.setCount(Math.min(logVol, logStack.getMaxStackSize()));
               drops.add(drop);
            }
         }
      }

      return new LogsAndSticks(drops, (int)(stickVol * 8.0F));
   }

   public void setDropItem(Item item) {
      this.dropItem = item;
   }

   public void setItemMultiplier(float multiplier) {
      this.item_multiplier = multiplier;
   }

   public void setFakeLogMultiplier(float multiplier) {
      this.fake_log_multiplier = multiplier;
   }

   public void setFakeLog(Item fakeLog) {
      this.fakeLog = fakeLog;
   }

   protected boolean showSeasonalTooltip() {
      return true;
   }
}
