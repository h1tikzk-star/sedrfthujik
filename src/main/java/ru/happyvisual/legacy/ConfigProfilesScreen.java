package ru.happyvisual.legacy;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public final class ConfigProfilesScreen extends Screen {
    public ConfigProfilesScreen() {
        super(new LiteralText("HappyVisual Profiles"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        int right = this.width / 2 + 10;
        int y = Math.max(40, this.height / 2 - 65);
        int step = 25;

        addButton(new ButtonWidget(left, y, 140, 20, new LiteralText("Save profile 1"), button ->
                button.setMessage(new LiteralText(HVConfig.saveProfile(1) ? "Profile 1 saved" : "Save failed"))));
        addButton(new ButtonWidget(right, y, 140, 20, new LiteralText("Load profile 1"), button ->
                button.setMessage(new LiteralText(HVConfig.loadProfile(1) ? "Profile 1 loaded" : "Profile 1 empty"))));
        y += step;

        addButton(new ButtonWidget(left, y, 140, 20, new LiteralText("Save profile 2"), button ->
                button.setMessage(new LiteralText(HVConfig.saveProfile(2) ? "Profile 2 saved" : "Save failed"))));
        addButton(new ButtonWidget(right, y, 140, 20, new LiteralText("Load profile 2"), button ->
                button.setMessage(new LiteralText(HVConfig.loadProfile(2) ? "Profile 2 loaded" : "Profile 2 empty"))));
        y += step;

        addButton(new ButtonWidget(left, y, 140, 20, new LiteralText("Save profile 3"), button ->
                button.setMessage(new LiteralText(HVConfig.saveProfile(3) ? "Profile 3 saved" : "Save failed"))));
        addButton(new ButtonWidget(right, y, 140, 20, new LiteralText("Load profile 3"), button ->
                button.setMessage(new LiteralText(HVConfig.loadProfile(3) ? "Profile 3 loaded" : "Profile 3 empty"))));
        y += step + 5;

        addButton(new ButtonWidget(this.width / 2 - 70, y, 140, 20, new LiteralText("Back"), button ->
                this.client.openScreen(new SettingsScreen())));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        super.render(matrices, mouseX, mouseY, delta);
        textRenderer.drawWithShadow(matrices, "Three local config profiles",
                this.width / 2.0F - 72, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.client != null) {
            this.client.openScreen(new SettingsScreen());
        }
    }
}
