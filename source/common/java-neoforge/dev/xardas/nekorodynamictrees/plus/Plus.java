package dev.xardas.nekorodynamictrees.plus;

import com.dtteam.dynamictrees.data.builder.BranchLoaderBuilder;

import dev.xardas.nekorodynamictrees.NekoroDynamicTrees;
import dev.xardas.nekorodynamictrees.plus.data.DTPLootTableHandler;
import dev.xardas.nekorodynamictrees.plus.init.DTPRegistries;
import dev.xardas.nekorodynamictrees.plus.resources.JsonRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Cacti and huge mushrooms as dynamic trees: the code of Dynamic Trees Plus (MIT), registered under this mod's id so
 * it also runs next to the original. Its tree packs read nekoro_cap_properties and
 * nekoro_mushroom_shape_kits/configurations, so neither mod reads the other's files.
 */
public final class Plus {
    public static final ResourceLocation CACTUS = location("cactus");
    public static final ResourceLocation MUSHROOM = location("mushroom");

    private Plus() { }

    public static void register(IEventBus bus) {
        DTPRegistries.setup();
        bus.register(DTPRegistries.class);
        bus.register(JsonRegistries.class);
        bus.register(DTPLootTableHandler.class);
        bus.addListener(GatherDataEvent.class, event -> BranchLoaderBuilder.branchBuilders.put(CACTUS,
                (parent, existingFileHelper) -> new BranchLoaderBuilder(CACTUS, parent, existingFileHelper)));
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Client.register(bus);
        }
    }

    public static ResourceLocation location(String path) {
        return NekoroDynamicTrees.id(path);
    }

    /** Kept apart so a server never loads the model classes. */
    private static final class Client {
        static void register(IEventBus bus) {
            bus.register(dev.xardas.nekorodynamictrees.plus.event.BakedModelEventHandler.class);
        }
    }
}
