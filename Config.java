package vis;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Config {
    public static Config get = new Config();

    // hands and swing
    public int swingStyle = 0;
    public float swingSpeed = 1f;
    public boolean noEquipAnimation = false;
    public float handX = 0f, handY = 0f, handZ = 0f, handScale = 1f;

    // combat
    public boolean hitboxes = false, hitboxPlayers = true, hitboxMobs = true, hitboxItems = false;
    public float hitboxWidth = 2f;
    public int hitboxColor = 0;
    public boolean targetCircle = false;
    public int targetColor = 2;
    public boolean hitParticles = false, hitSound = false;

    // view
    public boolean zoom = true;
    public float zoomFactor = 4f;
    public boolean noHurtShake = false, lowFire = false, noFire = false;
    public boolean crosshair = false, crosshairDot = false;
    public int crosshairSize = 4, crosshairGap = 2, crosshairColor = 0;
    public boolean blockOutline = false;
    public int blockColor = 0;
    public float blockWidth = 2f;
    public boolean toggleSprint = false;

    // hud
    public boolean fps = true, ping = false, coords = true, cps = false, keys = false;
    public boolean armor = false, effects = false, clock = false, speed = false, targetInfo = false;
    public boolean hudBackground = true;
    public int hudColor = 0;
    public Map<String, int[]> positions = new HashMap<>();

    public static final int[] COLORS = {0xFFFFFFFF, 0xFF9AA0A6, 0xFFE0564F, 0xFFE8A33D, 0xFFE6D35C,
            0xFF6FBF73, 0xFF5AB4C4, 0xFF5B84D6, 0xFF9B72CF, 0xFF101010};
    public static final String[] COLOR_NAMES = {"Белый", "Серый", "Красный", "Оранжевый", "Жёлтый",
            "Зелёный", "Бирюзовый", "Синий", "Фиолетовый", "Чёрный"};

    public static int color(int index) {
        return COLORS[Math.floorMod(index, COLORS.length)];
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("visuals.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config read = GSON.fromJson(Files.readString(file()), Config.class);
                if (read != null) get = read;
                if (get.positions == null) get.positions = new HashMap<>();
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[visuals] config not loaded: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(get));
        } catch (IOException e) {
            System.err.println("[visuals] config not saved: " + e.getMessage());
        }
    }
}
