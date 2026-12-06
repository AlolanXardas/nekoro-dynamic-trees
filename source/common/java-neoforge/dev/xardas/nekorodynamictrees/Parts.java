package dev.xardas.nekorodynamictrees;

import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The parts of this mod, one per tree mod. A part runs only when its tree mod is loaded. The original Dynamic Trees
 * addon for that mod comes first (user, 2026-12-06): while it is installed, the matching part stays off as a whole
 * (tree pack, blocks, built-in packs, loot tables, recipes), unless config/Nekoro/dynamic_trees.json says "on".
 */
public final class Parts {
    private static final Logger LOGGER = LogManager.getLogger("Nekoro Dynamic Trees");

    /** part name -> the tree mod it needs and the original addons that take its place */
    private record Part(String mod, List<String> addons) { }

    private static final Map<String, Part> PARTS = new LinkedHashMap<>();
    static {
        PARTS.put("ecologics", new Part("ecologics", List.of("dtecologics")));
        PARTS.put("terralith", new Part("terralith", List.of("dtterralith")));
        PARTS.put("bwg", new Part("biomeswevegone", List.of("dtbwg")));
        PARTS.put("bop", new Part("biomesoplenty", List.of("dtbop")));
        PARTS.put("croptopia", new Part("croptopia", List.of("dtcroptopia")));
        PARTS.put("vinery", new Part("vinery", List.of("letsdodynamictrees")));
        PARTS.put("cobblemon", new Part("cobblemon", List.of("cobblemontrees")));
    }

    private static Map<String, Boolean> active;

    private Parts() { }

    /** Whether the part runs; decided once, at the start of the game. */
    public static synchronized boolean active(String part) {
        if (active == null) {
            decide();
        }
        return active.getOrDefault(part, false);
    }

    private static void decide() {
        JsonObject modes = read();
        active = new LinkedHashMap<>();
        PARTS.forEach((name, part) -> {
            String mode = modes.has(name) ? modes.get(name).getAsString().trim().toLowerCase(Locale.ROOT) : "auto";
            boolean on;
            if (!ModList.get().isLoaded(part.mod()) || mode.equals("off")) {
                on = false;
            } else if (mode.equals("on")) {
                on = true;
            } else {
                String addon = part.addons().stream().filter(ModList.get()::isLoaded).findFirst().orElse(null);
                on = addon == null;
                if (!on) {
                    LOGGER.info("The {} trees of Nekoro Dynamic Trees are off: the Dynamic Trees addon {} is installed"
                            + " and takes their place", name, addon);
                }
            }
            active.put(name, on);
        });
    }

    private static final String DEFAULTS = """
            // Nekoro Dynamic Trees: which parts run. Changes need a restart of the game.
            // "auto": on when its mod is installed, but off while the original Dynamic Trees addon for that mod is
            //         installed too, which then makes those trees itself.
            // "on":   on whenever its mod is installed, also next to the original addon.
            // "off":  never.
            {
              "ecologics": "auto",
              "terralith": "auto",
              "bwg": "auto",
              "bop": "auto",
              "croptopia": "auto",
              "vinery": "auto",
              "cobblemon": "auto"
            }
            """;

    private static JsonObject read() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("Nekoro").resolve("dynamic_trees.json");
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULTS, StandardCharsets.UTF_8);
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                return parse(reader);
            }
        } catch (Exception e) {
            LOGGER.error("Could not read {}, using the defaults", file, e);
            return parse(new StringReader(DEFAULTS));
        }
    }

    private static JsonObject parse(Reader reader) {
        JsonReader json = new JsonReader(reader);
        json.setLenient(true);
        return JsonParser.parseReader(json).getAsJsonObject();
    }

    /** {"type": "nekorodynamictrees:part", "part": "bop"} in loot tables and recipes of a part. */
    public record PartCondition(String part) implements ICondition {
        public static final MapCodec<PartCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.fieldOf("part").forGetter(PartCondition::part)).apply(i, PartCondition::new));

        @Override
        public boolean test(IContext context) {
            return active(part);
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }

    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, NekoroDynamicTrees.MOD_ID);

    static {
        CONDITIONS.register("part", () -> PartCondition.CODEC);
    }

    static void register(IEventBus bus) {
        CONDITIONS.register(bus);
    }
}
