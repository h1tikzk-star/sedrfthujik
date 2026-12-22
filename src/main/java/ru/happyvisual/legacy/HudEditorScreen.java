package ru.happyvisual.legacy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

import java.util.List;

public final class HudEditorScreen extends Screen {
    private String draggingId;
    private double dragOffsetX;
    private double dragOffsetY;

    public HudEditorScreen() {
        super(new LiteralText("HappyVisual HUD Editor"));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        MinecraftClient client = MinecraftClient.getInstance();
        float scale = HVConfig.hudScale();
        List<HVHud.Panel> panels = HVHud.editorPanels(client);

        textRenderer.drawWithShadow(matrices, "HUD EDITOR", 12, 12, 0xFFFFFFFF);
        textRenderer.drawWithShadow(matrices, "Drag panels with left mouse. Right-click a panel to reset its position.",
                12, 25, 0xFFB8C2D8);

        for (HVHud.Panel panel : panels) {
            int x = Math.round(panel.x * scale);
            int y = Math.round(panel.y * scale);
            int width = Math.max(40, Math.round(panel.width * scale));
            int height = Math.max(22, Math.round(panel.height * scale));

            int fill = draggingId != null && draggingId.equals(panel.id) ? 0xCC23364D : 0xB9101420;
            DrawableHelper.fill(matrices, x, y, x + width, y + height, fill);
            DrawableHelper.fill(matrices, x, y, x + width, y + 2, HVHud.accent());
            DrawableHelper.fill(matrices, x, y + height - 1, x + width, y + height, HVHud.accent());
            DrawableHelper.fill(matrices, x, y, x + 1, y + height, HVHud.accent());
            DrawableHelper.fill(matrices, x + width - 1, y, x + width, y + height, HVHud.accent());
            textRenderer.drawWithShadow(matrices, panel.title, x + 6, y + 7, 0xFFFFFFFF);
        }

        textRenderer.drawWithShadow(matrices, "ESC — close | Right click — reset panel position",
                12, this.height - 18, 0xFFFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        MinecraftClient client = MinecraftClient.getInstance();
        float scale = HVConfig.hudScale();
        List<HVHud.Panel> panels = HVHud.editorPanels(client);

        for (int i = panels.size() - 1; i >= 0; i--) {
            HVHud.Panel panel = panels.get(i);
            double x = panel.x * scale;
            double y = panel.y * scale;
            double width = panel.width * scale;
            double height = panel.height * scale;

            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
                if (button == 1) {
                    HVConfig.resetPanelPosition(panel.id);
                    return true;
                }
                if (button == 0) {
                    draggingId = panel.id;
                    dragOffsetX = mouseX / scale - panel.x;
                    dragOffsetY = mouseY / scale - panel.y;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingId != null && button == 0) {
            float scale = HVConfig.hudScale();
            int x = Math.max(0, (int) Math.round(mouseX / scale - dragOffsetX));
            int y = Math.max(0, (int) Math.round(mouseY / scale - dragOffsetY));
            HVConfig.setPanelPosition(draggingId, x, y);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingId = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        HVConfig.save();
        if (this.client != null) {
            this.client.openScreen(new SettingsScreen());
        }
    }
}
