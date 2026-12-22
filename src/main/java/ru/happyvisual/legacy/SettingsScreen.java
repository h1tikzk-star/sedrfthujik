package ru.happyvisual.legacy;

import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public final class SettingsScreen extends Screen {
    public SettingsScreen() {
        super(new LiteralText("HappyVisual Legacy"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 148;
        int right = this.width / 2 + 8;
        int y = Math.max(28, (this.height - 270) / 2);
        int step = 22;

        addToggle(left, y, "HUD", () -> HVConfig.hudEnabled, value -> HVConfig.hudEnabled = value);
        addToggle(right, y, "FPS", () -> HVConfig.fps, value -> HVConfig.fps = value);
        y += step;

        addToggle(left, y, "Ping", () -> HVConfig.ping, value -> HVConfig.ping = value);
        addToggle(right, y, "Coordinates", () -> HVConfig.coordinates, value -> HVConfig.coordinates = value);
        y += step;

        addToggle(left, y, "Keystrokes", () -> HVConfig.keystrokes, value -> HVConfig.keystrokes = value);
        addToggle(right, y, "Armor HUD", () -> HVConfig.armorHud, value -> HVConfig.armorHud = value);
        y += step;

        addToggle(left, y, "Potion HUD", () -> HVConfig.potionHud, value -> HVConfig.potionHud = value);
        addToggle(right, y, "Self status", () -> HVConfig.selfStatusHud, value -> HVConfig.selfStatusHud = value);
        y += step;

        addToggle(left, y, "Totem counter", () -> HVConfig.totemsHud, value -> HVConfig.totemsHud = value);
        addToggle(right, y, "Item use timer", () -> HVConfig.useProgressHud, value -> HVConfig.useProgressHud = value);
        y += step;

        addToggle(left, y, "World time", () -> HVConfig.worldTimeHud, value -> HVConfig.worldTimeHud = value);
        addCycleButton(right, y, "Theme", themeName(), () -> {
            HVConfig.themeIndex = (HVConfig.themeIndex + 1) % 4;
            return themeName();
        });
        y += step;

        addToggle(left, y, "Direction", () -> HVConfig.directionHud, value -> HVConfig.directionHud = value);
        addToggle(right, y, "Speed", () -> HVConfig.speedHud, value -> HVConfig.speedHud = value);
        y += step;

        addToggle(left, y, "Held item", () -> HVConfig.heldItemHud, value -> HVConfig.heldItemHud = value);
        addToggle(right, y, "Fullbright", () -> HVConfig.fullBright, value -> HVConfig.fullBright = value);
        y += step;

        addCycleButton(left, y, "HUD scale", scaleName(), () -> {
            HVConfig.hudScaleIndex = (HVConfig.hudScaleIndex + 1) % 5;
            return scaleName();
        });
        addCycleButton(right, y, "Panel opacity", opacityName(), () -> {
            HVConfig.panelOpacityIndex = (HVConfig.panelOpacityIndex + 1) % 5;
            return opacityName();
        });
        y += step;

        addButton(new ButtonWidget(left, y, 140, 20, new LiteralText("Edit HUD"), button ->
                this.client.openScreen(new HudEditorScreen())));
        addButton(new ButtonWidget(right, y, 140, 20, new LiteralText("Profiles"), button ->
                this.client.openScreen(new ConfigProfilesScreen())));
        y += step + 3;

        addButton(new ButtonWidget(this.width / 2 - 70, y, 140, 20,
                new LiteralText("Save and close"), button -> {
            HVConfig.save();
            this.client.openScreen(null);
        }));
    }

    private void addToggle(int x, int y, String name, Getter getter, Setter setter) {
        ButtonWidget button = new ButtonWidget(x, y, 140, 20, label(name, getter.get()), widget -> {
            boolean next = !getter.get();
            setter.set(next);
            widget.setMessage(label(name, next));
            HVConfig.save();
        });
        addButton(button);
    }

    private void addCycleButton(int x, int y, String name, String value, ValueCycle cycle) {
        ButtonWidget button = new ButtonWidget(x, y, 140, 20,
                new LiteralText(name + ": " + value), widget -> {
            widget.setMessage(new LiteralText(name + ": " + cycle.next()));
            HVConfig.save();
        });
        addButton(button);
    }

    private Text label(String name, boolean enabled) {
        return new LiteralText(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private String themeName() {
        switch (HVConfig.themeIndex) {
            case 1: return "Violet";
            case 2: return "Green";
            case 3: return "Amber";
            default: return "Cyan";
        }
    }

    private String scaleName() {
        return Math.round(HVConfig.hudScale() * 100.0F) + "%";
    }

    private String opacityName() {
        return Math.round(HVConfig.panelAlpha() * 100.0F / 255.0F) + "%";
    }

    private void renderParticles(MatrixStack matrices) {
        if (!HVConfig.menuParticles) return;
        long time = System.currentTimeMillis();
        for (int i = 0; i < 32; i++) {
            double phase = time / (1100.0 + (i % 5) * 170.0) + i * 2.399963;
            int x = (int) ((i * 83 + Math.sin(phase) * 28 + this.width) % this.width);
            int y = (int) ((i * 47 + Math.cos(phase * 0.8) * 22 + this.height) % this.height);
            int alpha = 45 + (i * 7 % 80);
            int color = (alpha << 24) | (HVHud.accent() & 0x00FFFFFF);
            DrawableHelper.fill(matrices, x, y, x + 2, y + 2, color);
        }
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        renderParticles(matrices);
        super.render(matrices, mouseX, mouseY, delta);
        textRenderer.drawWithShadow(matrices, "Right Shift — HappyVisual Legacy",
                this.width / 2.0F - 82, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        HVConfig.save();
        super.onClose();
    }

    private interface Getter { boolean get(); }
    private interface Setter { void set(boolean value); }
    private interface ValueCycle { String next(); }
}
