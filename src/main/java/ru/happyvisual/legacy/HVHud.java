package ru.happyvisual.legacy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class HVHud {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB8C2D8;
    private static final int[] ACCENTS = {0xFF72D5FF, 0xFFB68CFF, 0xFF70E0A1, 0xFFFFB86B};

    private static long fpsWindowStart = System.currentTimeMillis();
    private static int fpsFrames;
    private static int displayedFps;

    private HVHud() { }

    public static void render(MatrixStack matrices, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!HVConfig.hudEnabled || client.player == null || client.world == null || client.options.hudHidden) {
            return;
        }

        float scale = HVConfig.hudScale();
        matrices.push();
        matrices.scale(scale, scale, 1.0F);

        List<String> info = new ArrayList<String>();
        info.add("HAPPYVISUAL LEGACY");

        if (HVConfig.fps) {
            info.add("FPS: " + currentFps());
        }
        if (HVConfig.ping) {
            PlayerListEntry entry = client.getNetworkHandler() == null ? null
                    : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            info.add("PING: " + (entry == null ? "—" : entry.getLatency() + " ms"));
        }
        if (HVConfig.coordinates) {
            info.add(String.format("XYZ: %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()));
        }
        if (HVConfig.selfStatusHud) {
            info.add(String.format("HP: %.1f  FOOD: %d  XP: %d",
                    client.player.getHealth(),
                    client.player.getHungerManager().getFoodLevel(),
                    client.player.experienceLevel));
        }
        if (HVConfig.totemsHud) {
            info.add("TOTEMS: " + countTotems(client));
        }
        if (HVConfig.worldTimeHud) {
            long time = client.world.getTimeOfDay() % 24000L;
            long hours = (time / 1000L + 6L) % 24L;
            long minutes = (time % 1000L) * 60L / 1000L;
            info.add(String.format("WORLD: %02d:%02d", hours, minutes));
        }

        int x = 7;
        int y = 7;
        int width = textWidth(client, info) + 16;
        int height = info.size() * 11 + 10;
        panel(matrices, x, y, width, height);
        int textY = y + 6;
        for (int i = 0; i < info.size(); i++) {
            draw(client, matrices, info.get(i), x + 8, textY, i == 0 ? accent() : WHITE);
            textY += 11;
        }

        if (HVConfig.keystrokes) {
            drawKeys(client, matrices, 7, y + height + 7);
        }
        if (HVConfig.armorHud) {
            drawArmor(client, matrices);
        }
        if (HVConfig.potionHud) {
            drawPotions(client, matrices);
        }
        if (HVConfig.useProgressHud) {
            drawUseProgress(client, matrices);
        }

        matrices.pop();
    }

    private static int countTotems(MinecraftClient client) {
        int count = 0;
        for (ItemStack stack : client.player.inventory.main) {
            if (!stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                count += stack.getCount();
            }
        }
        for (ItemStack stack : client.player.inventory.offHand) {
            if (!stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void drawKeys(MinecraftClient client, MatrixStack matrices, int x, int y) {
        panel(matrices, x, y, 92, 52);
        draw(client, matrices, key(client.options.keyForward.isPressed(), "W"), x + 38, y + 6, WHITE);
        draw(client, matrices,
                key(client.options.keyLeft.isPressed(), "A") + "  "
                        + key(client.options.keyBack.isPressed(), "S") + "  "
                        + key(client.options.keyRight.isPressed(), "D"),
                x + 17, y + 20, WHITE);
        draw(client, matrices, "JUMP " + (client.options.keyJump.isPressed() ? "ON" : "OFF"),
                x + 17, y + 35, MUTED);
    }

    private static String key(boolean pressed, String name) {
        return pressed ? "[" + name + "]" : name;
    }

    private static void drawArmor(MinecraftClient client, MatrixStack matrices) {
        List<String> lines = new ArrayList<String>();
        for (ItemStack stack : client.player.getArmorItems()) {
            if (!stack.isEmpty()) {
                String name = stack.getName().getString();
                if (stack.isDamageable()) {
                    int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                    name += " " + remaining + "/" + stack.getMaxDamage();
                }
                lines.add(name);
            }
        }
        if (lines.isEmpty()) {
            return;
        }
        int x = scaledWidth(client) - 150;
        int y = 7;
        int width = textWidth(client, lines) + 14;
        int height = lines.size() * 11 + 8;
        panel(matrices, x, y, width, height);
        int textY = y + 5;
        for (String line : lines) {
            draw(client, matrices, line, x + 7, textY, WHITE);
            textY += 11;
        }
    }

    private static void drawPotions(MinecraftClient client, MatrixStack matrices) {
        List<String> lines = new ArrayList<String>();
        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            String name = effect.getEffectType().getName().getString();
            int seconds = Math.max(0, effect.getDuration() / 20);
            lines.add(name + " " + (effect.getAmplifier() + 1) + " ("
                    + (seconds / 60) + ":" + String.format("%02d", seconds % 60) + ")");
        }
        if (lines.isEmpty()) {
            return;
        }
        int x = 7;
        int y = scaledHeight(client) - lines.size() * 12 - 8;
        int width = textWidth(client, lines) + 14;
        int height = lines.size() * 12 + 8;
        panel(matrices, x, y, width, height);
        int textY = y + 5;
        for (String line : lines) {
            draw(client, matrices, line, x + 7, textY, MUTED);
            textY += 12;
        }
    }

    private static void drawUseProgress(MinecraftClient client, MatrixStack matrices) {
        if (!client.player.isUsingItem()) {
            return;
        }
        int elapsed = Math.max(0, client.player.getItemUseTime());
        int seconds = elapsed / 20;
        int tenths = (elapsed % 20) / 2;
        String line = "ITEM USE: " + seconds + "." + tenths + "s";
        int width = client.textRenderer.getWidth(line) + 16;
        int x = (scaledWidth(client) - width) / 2;
        int y = scaledHeight(client) - 72;
        panel(matrices, x, y, width, 22);
        draw(client, matrices, line, x + 8, y + 7, WHITE);
    }

    private static int currentFps() {
        long now = System.currentTimeMillis();
        fpsFrames++;
        long elapsed = now - fpsWindowStart;
        if (elapsed >= 1000L) {
            displayedFps = (int) (fpsFrames * 1000L / elapsed);
            fpsFrames = 0;
            fpsWindowStart = now;
        }
        return displayedFps;
    }

    private static int scaledWidth(MinecraftClient client) {
        return (int) (client.getWindow().getScaledWidth() / HVConfig.hudScale());
    }

    private static int scaledHeight(MinecraftClient client) {
        return (int) (client.getWindow().getScaledHeight() / HVConfig.hudScale());
    }

    private static int textWidth(MinecraftClient client, List<String> lines) {
        int max = 0;
        for (String line : lines) {
            max = Math.max(max, client.textRenderer.getWidth(line));
        }
        return max;
    }

    private static int accent() {
        return ACCENTS[Math.max(0, Math.min(ACCENTS.length - 1, HVConfig.themeIndex))];
    }

    private static void panel(MatrixStack matrices, int x, int y, int width, int height) {
        int alpha = HVConfig.panelAlpha();
        int background = (alpha << 24) | 0x00101420;
        DrawableHelper.fill(matrices, x, y, x + width, y + height, background);
        DrawableHelper.fill(matrices, x, y, x + width, y + 1, accent());
    }

    private static void draw(MinecraftClient client, MatrixStack matrices, String text, int x, int y, int color) {
        client.textRenderer.drawWithShadow(matrices, text, (float) x, (float) y, color);
    }
}
