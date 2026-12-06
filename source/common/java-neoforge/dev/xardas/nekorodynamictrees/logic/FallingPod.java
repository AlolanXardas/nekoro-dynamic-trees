package dev.xardas.nekorodynamictrees.logic;

import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.block.pod.Pod;
import com.dtteam.dynamictrees.block.pod.PodBlock;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Pod type nekorodynamictrees:falling: its block is a FallingPodBlock. */
public class FallingPod extends Pod {
    public static final TypedRegistry.EntryType<Pod> TYPE = TypedRegistry.newType(FallingPod::new);

    public FallingPod(ResourceLocation name) {
        super(name);
    }

    @Override
    protected PodBlock createBlock(BlockBehaviour.Properties properties) {
        return new FallingPodBlock(properties, this);
    }
}
