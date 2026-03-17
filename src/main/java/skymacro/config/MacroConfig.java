package skymacro.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class MacroConfig {
    public static double startDelaySeconds = 5.0;
    public static double sideIntervalSeconds = 68.0;
    public static double holdWAfterSideSeconds = 2.0;
    public static double setPitch = 0;
    public static double setYaw = 0;

    public static boolean holdW = true;
    public static boolean holdLeftClick = true;
    public static boolean alternateSides = true;
    public static boolean startLeft = true;
    public static boolean holdWAlways = false;

    public static boolean pestMacroEnabled = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("macro.json");

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            System.out.println("[Macro] Config file did not exist, created default config.");
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);

            if (data == null) {
                System.out.println("[Macro] Config was empty, saving defaults.");
                save();
                return;
            }

            startDelaySeconds = Math.max(0, data.startDelaySeconds);
            sideIntervalSeconds = Math.max(0.1, data.sideIntervalSeconds);
            holdWAfterSideSeconds = Math.max(0, data.holdWAfterSideSeconds);

            setYaw = data.setYaw;
            setPitch = data.setPitch;

            holdW = data.holdW;
            holdLeftClick = data.holdLeftClick;
            alternateSides = data.alternateSides;
            startLeft = data.startLeft;
            holdWAlways = data.holdWAlways;

            pestMacroEnabled = data.pestMacroEnabled;

            System.out.println("[Macro] Config loaded successfully.");
            System.out.println("[Macro] startDelaySeconds = " + startDelaySeconds);
            System.out.println("[Macro] sideIntervalSeconds = " + sideIntervalSeconds);
            System.out.println("[Macro] holdWAfterSideSeconds = " + holdWAfterSideSeconds);
            System.out.println("[Macro] setYaw = " + setYaw);
            System.out.println("[Macro] setPitch = " + setPitch);
            System.out.println("[Macro] holdW = " + holdW);
            System.out.println("[Macro] holdLeftClick = " + holdLeftClick);
            System.out.println("[Macro] alternateSides = " + alternateSides);
            System.out.println("[Macro] startLeft = " + startLeft);
            System.out.println("[Macro] holdWAlways = " + holdWAlways);
        } catch (IOException | JsonSyntaxException e) {
            System.out.println("[Macro] Failed to load config: " + e.getMessage());
            System.out.println("[Macro] Saving default config instead.");
            save();
        } catch (Exception e) {
            System.out.println("[Macro] Unexpected config error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            ConfigData data = new ConfigData();
            data.startDelaySeconds = startDelaySeconds;
            data.sideIntervalSeconds = sideIntervalSeconds;
            data.holdWAfterSideSeconds = holdWAfterSideSeconds;
            data.holdW = holdW;
            data.holdLeftClick = holdLeftClick;
            data.alternateSides = alternateSides;
            data.startLeft = startLeft;
            data.holdWAlways = holdWAlways;
            data.setYaw = setYaw;
            data.setPitch = setPitch;
            data.pestMacroEnabled = pestMacroEnabled;

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }

            System.out.println("[Macro] Config saved.");
        } catch (IOException e) {
            System.out.println("[Macro] Failed to save config: " + e.getMessage());
        }
    }

    private static class ConfigData {
        double startDelaySeconds = 5.0;
        double sideIntervalSeconds = 68.0;
        double holdWAfterSideSeconds = 2.0;
        double setYaw = 0;
        double setPitch = 0;

        boolean holdW = true;
        boolean holdLeftClick = true;
        boolean alternateSides = true;
        boolean startLeft = true;
        boolean holdWAlways = false;

        boolean pestMacroEnabled = false;
    }
}