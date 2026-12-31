package larp;
import com.google.gson.Gson;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public Set<String> on = new HashSet<>();
    public Map<String, int[]> pos = new HashMap<>();
    public int color = 0xFF1E90FF;
    public Set<String> fav = new HashSet<>();
    public Map<String, Float> scale = new HashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("larp.json");

    static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) { }
        return new Config();
    }
    public void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); }
        catch (Exception e) { e.printStackTrace(); }
    }
}
