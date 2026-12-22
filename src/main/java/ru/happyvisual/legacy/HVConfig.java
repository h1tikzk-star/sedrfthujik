package ru.happyvisual.legacy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class HVConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path ROOT = FabricLoader.getInstance().getConfigDir().resolve("happyvisual-legacy");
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
    public static boolean directionHud = true;
    public static boolean speedHud = true;
    public static boolean heldItemHud = true;
    public static boolean fullBright = false;
    public static boolean menuParticles = true;
    public static double restoreGamma = -1.0;
    public static int themeIndex = 0;
    public static int hudScaleIndex = 2;
    public static int panelOpacityIndex = 3;

    public static int mainHudX = 7, mainHudY = 7;
    public static int keysHudX = -1, keysHudY = -1;
    public static int armorHudX = -1, armorHudY = -1;
    public static int potionHudX = -1, potionHudY = -1;
    public static int useHudX = -1, useHudY = -1;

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

    public static int panelX(String id, int fallback) {
        switch (id) {
            case "main": return mainHudX < 0 ? fallback : mainHudX;
            case "keys": return keysHudX < 0 ? fallback : keysHudX;
            case "armor": return armorHudX < 0 ? fallback : armorHudX;
            case "potions": return potionHudX < 0 ? fallback : potionHudX;
            case "use": return useHudX < 0 ? fallback : useHudX;
            default: return fallback;
        }
    }

    public static int panelY(String id, int fallback) {
        switch (id) {
            case "main": return mainHudY < 0 ? fallback : mainHudY;
            case "keys": return keysHudY < 0 ? fallback : keysHudY;
            case "armor": return armorHudY < 0 ? fallback : armorHudY;
            case "potions": return potionHudY < 0 ? fallback : potionHudY;
            case "use": return useHudY < 0 ? fallback : useHudY;
            default: return fallback;
        }
    }

    public static void setPanelPosition(String id, int x, int y) {
        switch (id) {
            case "main": mainHudX = x; mainHudY = y; break;
            case "keys": keysHudX = x; keysHudY = y; break;
            case "armor": armorHudX = x; armorHudY = y; break;
            case "potions": potionHudX = x; potionHudY = y; break;
            case "use": useHudX = x; useHudY = y; break;
        }
        save();
    }

    public static void resetPanelPosition(String id) {
        switch (id) {
            case "main": mainHudX = 7; mainHudY = 7; break;
            case "keys": keysHudX = -1; keysHudY = -1; break;
            case "armor": armorHudX = -1; armorHudY = -1; break;
            case "potions": potionHudX = -1; potionHudY = -1; break;
            case "use": useHudX = -1; useHudY = -1; break;
        }
        save();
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
                directionHud = data.directionHud;
                speedHud = data.speedHud;
                heldItemHud = data.heldItemHud;
                fullBright = data.fullBright;
                menuParticles = data.menuParticles;
                restoreGamma = data.restoreGamma;
                themeIndex = clamp(data.themeIndex, 0, 3);
                hudScaleIndex = clamp(data.hudScaleIndex, 0, 4);
                panelOpacityIndex = clamp(data.panelOpacityIndex, 0, 4);
                mainHudX = data.mainHudX;
                mainHudY = data.mainHudY;
                keysHudX = data.keysHudX;
                keysHudY = data.keysHudY;
                armorHudX = data.armorHudX;
                armorHudY = data.armorHudY;
                potionHudX = data.potionHudX;
                potionHudY = data.potionHudY;
                useHudX = data.useHudX;
                useHudY = data.useHudY;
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
        data.directionHud = directionHud;
        data.speedHud = speedHud;
        data.heldItemHud = heldItemHud;
        data.fullBright = fullBright;
        data.menuParticles = menuParticles;
        data.restoreGamma = restoreGamma;
        data.themeIndex = themeIndex;
        data.hudScaleIndex = hudScaleIndex;
        data.panelOpacityIndex = panelOpacityIndex;
        data.mainHudX = mainHudX;
        data.mainHudY = mainHudY;
        data.keysHudX = keysHudX;
        data.keysHudY = keysHudY;
        data.armorHudX = armorHudX;
        data.armorHudY = armorHudY;
        data.potionHudX = potionHudX;
        data.potionHudY = potionHudY;
        data.useHudX = useHudX;
        data.useHudY = useHudY;

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(data, writer);
            }
        } catch (Exception exception) {
            System.err.println("[HappyVisual Legacy] Config save failed: " + exception.getMessage());
        }
    }

    public static boolean saveProfile(int slot) {
        if (slot < 1 || slot > 3) return false;
        try {
            save();
            Path target = ROOT.resolve("profiles").resolve("profile-" + slot + ".json");
            Files.createDirectories(target.getParent());
            Files.copy(FILE, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception exception) {
            System.err.println("[HappyVisual Legacy] Profile save failed: " + exception.getMessage());
            return false;
        }
    }

    public static boolean loadProfile(int slot) {
        if (slot < 1 || slot > 3) return false;
        Path source = ROOT.resolve("profiles").resolve("profile-" + slot + ".json");
        if (!Files.exists(source)) return false;
        try {
            Files.copy(source, FILE, StandardCopyOption.REPLACE_EXISTING);
            load();
            return true;
        } catch (Exception exception) {
            System.err.println("[HappyVisual Legacy] Profile load failed: " + exception.getMessage());
            return false;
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
        boolean directionHud = true;
        boolean speedHud = true;
        boolean heldItemHud = true;
        boolean fullBright = false;
        boolean menuParticles = true;
        double restoreGamma = -1.0;
        int themeIndex = 0;
        int hudScaleIndex = 2;
        int panelOpacityIndex = 3;
        int mainHudX = 7, mainHudY = 7;
        int keysHudX = -1, keysHudY = -1;
        int armorHudX = -1, armorHudY = -1;
        int potionHudX = -1, potionHudY = -1;
        int useHudX = -1, useHudY = -1;
    }
}
