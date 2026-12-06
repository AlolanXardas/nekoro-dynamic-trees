package dev.xardas.nekorodynamictrees;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.dtteam.dynamictrees.api.registry.Registry;
import com.dtteam.dynamictrees.api.registry.RegistryEntry;
import com.dtteam.dynamictrees.api.registry.TypedRegistry;
import com.dtteam.dynamictrees.api.resource.TreeResourceManager;
import com.dtteam.dynamictrees.api.resource.loading.StagedApplierResourceLoader.ApplierStage;
import com.dtteam.dynamictrees.deserialization.PropertyAppliers;

import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;

/**
 * What the parts of this mod add to Dynamic Trees, collected while the mod starts and handed over by the loader code
 * (NeoForge: Dynamic Trees' events; Fabric: its "dynamictrees" entrypoint) at the moment Dynamic Trees asks for it.
 */
public final class Setup {
    /** Entries for one Dynamic Trees registry (growth logic, features, cell kits...). */
    public record Entries<V extends RegistryEntry<V>>(Registry<V> registry, Consumer<Registry<V>> action) { }

    /** Types for one typed registry (species, family, leaves, fruit, pod... types named in the tree files). */
    public record Types<V extends RegistryEntry<V>>(TypedRegistry<V> registry, Consumer<TypedRegistry<V>> action) { }

    /** JSON properties of the tree files; identifier is the list Dynamic Trees names ("species", "family"). */
    public interface Appliers {
        void register(ApplierStage stage, PropertyAppliers<?, ?> appliers, String identifier);
    }

    /** A pack inside this jar, always on: datapacks/<name> or resourcepacks/<name>. */
    public record BuiltInPack(PackType type, String name, String title) { }

    public static final List<Entries<?>> ENTRIES = new ArrayList<>();
    public static final List<Types<?>> TYPES = new ArrayList<>();
    public static final List<Appliers> APPLIERS = new ArrayList<>();
    public static final List<Consumer<TreeResourceManager>> RESOURCE_LOADERS = new ArrayList<>();
    public static final List<Runnable> JSON_DESERIALIZERS = new ArrayList<>();
    /** After the tree packs are read (species, leaves and families exist). */
    public static final List<Runnable> AFTER_TREES = new ArrayList<>();
    /** After every mod registered its blocks. */
    public static final List<Runnable> COMMON = new ArrayList<>();
    public static final List<BuiltInPack> PACKS = new ArrayList<>();
    /**
     * Placed features of other mods that the Dynamic Trees versions replace. NeoForge: the built-in datapacks turn
     * their biome modifiers off; Fabric, where those mods add them in code, removes them from every biome.
     */
    public static final List<String> REMOVED_FEATURES = new ArrayList<>();
    /** Blocks drawn with cutout (mipped: cutout_mipped) on the client. */
    public static final List<Cutout> CUTOUT = new ArrayList<>();

    public record Cutout(Supplier<? extends Block> block, boolean mipped) { }

    private Setup() { }

    public static <V extends RegistryEntry<V>> void entries(Registry<V> registry, Consumer<Registry<V>> action) {
        ENTRIES.add(new Entries<>(registry, action));
    }

    public static <V extends RegistryEntry<V>> void types(TypedRegistry<V> registry, Consumer<TypedRegistry<V>> action) {
        TYPES.add(new Types<>(registry, action));
    }

    public static void appliers(Appliers appliers) {
        APPLIERS.add(appliers);
    }

    public static void resourceLoaders(Consumer<TreeResourceManager> action) {
        RESOURCE_LOADERS.add(action);
    }

    public static void jsonDeserializers(Runnable action) {
        JSON_DESERIALIZERS.add(action);
    }

    public static void afterTrees(Runnable action) {
        AFTER_TREES.add(action);
    }

    public static void common(Runnable action) {
        COMMON.add(action);
    }

    public static void pack(PackType type, String name, String title) {
        PACKS.add(new BuiltInPack(type, name, title));
    }

    public static void cutout(Supplier<? extends Block> block, boolean mipped) {
        CUTOUT.add(new Cutout(block, mipped));
    }

    public static void removeFeatures(String... placedFeatures) {
        REMOVED_FEATURES.addAll(List.of(placedFeatures));
    }
}
