package dev.xardas.nekorodynamictrees;

import java.nio.file.Path;
import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Packs inside this jar that are always on while their mod is loaded: datapacks/<name> (server data) and
 * resourcepacks/<name> (client resources). They hold what must not exist without that mod, like an atlas naming its
 * textures.
 */
public final class BuiltInPacks {
    private BuiltInPacks() { }

    public static void add(IEventBus bus, PackType type, String name, String title) {
        String folder = type == PackType.SERVER_DATA ? "datapacks" : "resourcepacks";
        bus.addListener(AddPackFindersEvent.class, event -> {
            if (event.getPackType() != type) {
                return;
            }
            Path path = ModList.get().getModFileById(NekoroDynamicTrees.MOD_ID).getFile().findResource(folder, name);
            PackLocationInfo info = new PackLocationInfo(NekoroDynamicTrees.MOD_ID + "/" + name,
                    Component.literal("Nekoro Dynamic Trees: " + title), PackSource.BUILT_IN, Optional.empty());
            Pack pack = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(path), type,
                    new PackSelectionConfig(true, Pack.Position.TOP, false));
            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            }
        });
    }
}
