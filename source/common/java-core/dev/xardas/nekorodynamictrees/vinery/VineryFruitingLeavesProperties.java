package dev.xardas.nekorodynamictrees.vinery;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry.EntryType;
import com.dtteam.dynamictrees.block.leaves.DynamicLeavesBlock;
import com.dtteam.dynamictrees.block.leaves.LeavesProperties;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** Leaves of the Vinery apple or dark cherry tree, which grow their fruit like Vinery's own leaves. */
public class VineryFruitingLeavesProperties extends LeavesProperties {
    public static final EntryType<LeavesProperties> APPLE = TypedRegistry.newType(name -> new VineryFruitingLeavesProperties(name, false));
    public static final EntryType<LeavesProperties> CHERRY = TypedRegistry.newType(name -> new VineryFruitingLeavesProperties(name, true));

    private final boolean cherry;

    public VineryFruitingLeavesProperties(ResourceLocation name, boolean cherry) {
        super(name);
        this.cherry = cherry;
    }

    @Override
    protected DynamicLeavesBlock createDynamicLeaves(Properties properties) {
        return new VineryFruitingLeavesBlock(this, properties, cherry);
    }
}
