// Ported from Dynamic Trees BWG by Max Hyper (MIT); see LICENSE.
package dev.xardas.nekorodynamictrees.bwg;

import org.jetbrains.annotations.NotNull;
import com.dtteam.dynamictrees.api.lazyvalue.MutableLazyValue;
import com.dtteam.dynamictrees.api.registry.RegistryHandler;
import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.branch.BasicBranchBlock;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.branch.ThickBranchBlock;
import com.dtteam.dynamictrees.data.DTDataProvider.BlockState;
import com.dtteam.dynamictrees.data.Generator.Dependencies;
import com.dtteam.dynamictrees.data.generator.BranchStateGenerator;
import com.dtteam.dynamictrees.tree.family.Family;
import com.dtteam.dynamictrees.utility.Optionals;
import com.dtteam.dynamictrees.utility.ResourceLocationUtils;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ImbuedLogFamily extends Family {
   public static final EntryType<Family> TYPE = TypedRegistry.newType(ImbuedLogFamily::new);
   protected Supplier<BranchBlock> imbuedBranch;
   protected Block primitiveImbuedLog;
   protected final MutableLazyValue<ImbuedLogFamily.ImbuedBranchStateGenerator> imbuedBranchStateGenerator = MutableLazyValue.supplied(
      ImbuedLogFamily.ImbuedBranchStateGenerator::new
   );

   public ImbuedLogFamily(ResourceLocation name) {
      super(name);
   }

   public void setupBlocks() {
      super.setupBlocks();
      this.imbuedBranch = this.setupBranch(this.createImbuedBranch(this.getBranchName("imbued_")), false);
   }

   protected BranchBlock createImbuedBranchBlock(ResourceLocation name) {
      BasicBranchBlock branch = new ThickBranchBlock(name, this.getProperties()) {
         public Optional<Block> getPrimitiveLog() {
            return this.getFamily() instanceof ImbuedLogFamily imbuedLogFamily ? imbuedLogFamily.getPrimitiveImbuedLog() : super.getPrimitiveLog();
         }
      };
      if (this.isFireProof()) {
         branch.setFireSpreadSpeed(0).setFlammability(0);
      }

      return branch;
   }

   protected Supplier<BranchBlock> createImbuedBranch(ResourceLocation name) {
      return RegistryHandler.addBlock(ResourceLocationUtils.suffix(name, this.getBranchNameSuffix()), () -> this.createImbuedBranchBlock(name));
   }

   public Family setPrimitiveImbuedLog(Block primitiveLog) {
      this.primitiveImbuedLog = primitiveLog;
      this.imbuedBranch.get().setPrimitiveLogDrops(new ItemStack[]{new ItemStack(primitiveLog)});
      return this;
   }

   public Optional<BranchBlock> getImbuedBranch() {
      return Optionals.ofBlock(this.imbuedBranch.get());
   }

   public Optional<Block> getPrimitiveImbuedLog() {
      return Optionals.ofBlock(this.primitiveImbuedLog);
   }

   public void generateStateData(BlockState provider) {
      super.generateStateData(provider);
      ((ImbuedLogFamily.ImbuedBranchStateGenerator)this.imbuedBranchStateGenerator.get()).generate(provider, this);
   }

   public void addBranchTextures(BiConsumer<String, ResourceLocation> textureConsumer, ResourceLocation primitiveLogLocation, Block sourceBlock) {
      Optional<Block> primImbued = this.getPrimitiveImbuedLog();
      if (primImbued.isPresent() && primImbued.get() == sourceBlock) {
         ResourceLocation bark = primitiveLogLocation;
         ResourceLocation rings = ResourceLocationUtils.suffix(primitiveLogLocation, "_top");
         if (this.textureOverrides.containsKey("imbued_branch")) {
            bark = (ResourceLocation)this.textureOverrides.get("imbued_branch");
         }

         if (this.textureOverrides.containsKey("imbued_branch_top")) {
            rings = (ResourceLocation)this.textureOverrides.get("imbued_branch_top");
         }

         textureConsumer.accept("bark", bark);
         textureConsumer.accept("rings", rings);
      } else {
         super.addBranchTextures(textureConsumer, primitiveLogLocation, sourceBlock);
      }
   }

   public static class ImbuedBranchStateGenerator extends BranchStateGenerator {
      public Dependencies gatherDependencies(@NotNull Family input) {
         return input instanceof ImbuedLogFamily castedInput
            ? new Dependencies().append(BRANCH, castedInput.getImbuedBranch()).append(PRIMITIVE_LOG, castedInput.getPrimitiveImbuedLog())
            : super.gatherDependencies(input);
      }
   }
}
