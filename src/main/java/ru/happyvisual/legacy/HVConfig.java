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
    public static boolean hudEnabled = true, fps = true, ping = true, coordinates = true;
    public static boolean cps = true, keystrokes = true, targetInfo = true, armorHud = true, potionHud = true;

    private HVConfig() { }

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            HVConfigData d = GSON.fromJson(reader, HVConfigData.class);
            if (d != null) {
                hudEnabled=d.hudEnabled; fps=d.fps; ping=d.ping; coordinates=d.coordinates;
                cps=d.cps; keystrokes=d.keystrokes; targetInfo=d.targetInfo;
                armorHud=d.armorHud; potionHud=d.potionHud;
            }
        } catch (Exception e) {
            System.err.println("[HappyVisual Legacy] Config read failed: " + e.getMessage());
        }
    }

    public static void save() {
        HVConfigData d = new HVConfigData();
        d.hudEnabled=hudEnabled; d.fps=fps; d.ping=ping; d.coordinates=coordinates;
        d.cps=cps; d.keystrokes=keystrokes; d.targetInfo=targetInfo;
        d.armorHud=armorHud; d.potionHud=potionHud;
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) { GSON.toJson(d, writer); }
        } catch (Exception e) {
            System.err.println("[HappyVisual Legacy] Config save failed: " + e.getMessage());
        }
    }

    private static final class HVConfigData {
        boolean hudEnabled=true, fps=true, ping=true, coordinates=true;
        boolean cps=true, keystrokes=true, targetInfo=true, armorHud=true, potionHud=true;
    }
}
