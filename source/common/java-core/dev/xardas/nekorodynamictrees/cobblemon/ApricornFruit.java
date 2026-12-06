package dev.xardas.nekorodynamictrees.cobblemon;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.fruit.Fruit;
import com.dtteam.dynamictrees.block.fruit.FruitBlock;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** An apricorn hanging under the leaves of an apricorn tree; its block falls when ripe (ApricornFruitBlock). */
public class ApricornFruit extends Fruit {
    public static final EntryType<Fruit> TYPE = TypedRegistry.newType(ApricornFruit::new);

    public ApricornFruit(ResourceLocation name) {
        super(name);
    }

    @Override
    protected FruitBlock createBlock(Properties properties) {
        return new ApricornFruitBlock(properties, this);
    }
}
