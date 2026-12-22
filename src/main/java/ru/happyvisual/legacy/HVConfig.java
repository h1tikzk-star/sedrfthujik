package ru.happyvisual.legacy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HVConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("happyvisual-legacy.json");

    public static boolean hudEnabled = true;
    public static boolean fps = true;
    public static boolean ping = true;
    public static boolean coordinates = true;
    public static boolean keystrokes = true;
    public static boolean armorHud = true;
    public static boolean potionHud = true;
    public static boolean selfStatusHud = true;
    public static boolean totemsHud = true;
    public static boolean useProgressHud = true;
    public static boolean worldTimeHud = false;
    public static int themeIndex = 0;
    public static int hudScaleIndex = 2;
    public static int panelOpacityIndex = 3;

    private HVConfig() { }

    public static float hudScale() {
        return 0.8F + clamp(hudScaleIndex, 0, 4) * 0.1F;
    }

    public static int panelAlpha() {
        return 112 + clamp(panelOpacityIndex, 0, 4) * 28;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            HVConfigData data = GSON.fromJson(reader, HVConfigData.class);
            if (data != null) {
                hudEnabled = data.hudEnabled;
                fps = data.fps;
                ping = data.ping;
                coordinates = data.coordinates;
                keystrokes = data.keystrokes;
                armorHud = data.armorHud;
                potionHud = data.potionHud;
                selfStatusHud = data.selfStatusHud;
                totemsHud = data.totemsHud;
                useProgressHud = data.useProgressHud;
                worldTimeHud = data.worldTimeHud;
                themeIndex = clamp(data.themeIndex, 0, 3);
                hudScaleIndex = clamp(data.hudScaleIndex, 0, 4);
                panelOpacityIndex = clamp(data.panelOpacityIndex, 0, 4);
            }
        } catch (Exception exception) {
            System.err.println("[HappyVisual Legacy] Config read failed: " + exception.getMessage());
        }
    }

    public static void save() {
        HVConfigData data = new HVConfigData();
        data.hudEnabled = hudEnabled;
        data.fps = fps;
        data.ping = ping;
        data.coordinates = coordinates;
        data.keystrokes = keystrokes;
        data.armorHud = armorHud;
        data.potionHud = potionHud;
        data.selfStatusHud = selfStatusHud;
        data.totemsHud = totemsHud;
        data.useProgressHud = useProgressHud;
        data.worldTimeHud = worldTimeHud;
        data.themeIndex = themeIndex;
        data.hudScaleIndex = hudScaleIndex;
        data.panelOpacityIndex = panelOpacityIndex;

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(data, writer);
            }
        } catch (Exception exception) {
            System.err.println("[HappyVisual Legacy] Config save failed: " + exception.getMessage());
        }
    }

    private static final class HVConfigData {
        boolean hudEnabled = true;
        boolean fps = true;
        boolean ping = true;
        boolean coordinates = true;
        boolean keystrokes = true;
        boolean armorHud = true;
        boolean potionHud = true;
        boolean selfStatusHud = true;
        boolean totemsHud = true;
        boolean useProgressHud = true;
        boolean worldTimeHud = false;
        int themeIndex = 0;
        int hudScaleIndex = 2;
        int panelOpacityIndex = 3;
    }
}
