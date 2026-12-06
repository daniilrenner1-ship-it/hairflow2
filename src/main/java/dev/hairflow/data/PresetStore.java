package dev.hairflow.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class PresetStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path dir() throws IOException {
        Path d = FabricLoader.getInstance().getConfigDir().resolve("hairflow").resolve("presets");
        Files.createDirectories(d);
        return d;
    }

    private static String safe(String name) {
        String s = name.replaceAll("[^\\p{L}\\p{N}_-]", "_");
        return s.isEmpty() ? "hair" : s;
    }

    public static void save(HairPreset p) throws IOException {
        try (Writer w = Files.newBufferedWriter(dir().resolve(safe(p.name) + ".json"), StandardCharsets.UTF_8)) {
            GSON.toJson(p, w);
        }
    }

    public static HairPreset load(String name) throws IOException {
        try (Reader r = Files.newBufferedReader(dir().resolve(safe(name) + ".json"), StandardCharsets.UTF_8)) {
            HairPreset p = GSON.fromJson(r, HairPreset.class);
            return p == null ? new HairPreset() : p;
        }
    }

    public static List<String> list() {
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(dir())) {
            s.map(x -> x.getFileName().toString())
             .filter(x -> x.endsWith(".json"))
             .forEach(x -> out.add(x.substring(0, x.length() - 5)));
        } catch (IOException ignored) { }
        return out;
    }
}
