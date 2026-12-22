package ru.happyvisual.legacy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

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

        List<String> info = mainInfo(client);
        int mainWidth = textWidth(client, info) + 16;
        int mainHeight = info.size() * 11 + 10;
        int mainX = HVConfig.panelX("main", 7);
        int mainY = HVConfig.panelY("main", 7);
        panel(matrices, mainX, mainY, mainWidth, mainHeight);
        int textY = mainY + 6;
        for (int i = 0; i < info.size(); i++) {
            draw(client, matrices, info.get(i), mainX + 8, textY, i == 0 ? accent() : WHITE);
            textY += 11;
        }

        if (HVConfig.keystrokes) {
            int keysX = HVConfig.panelX("keys", 7);
            int keysY = HVConfig.panelY("keys", mainY + mainHeight + 7);
            drawKeys(client, matrices, keysX, keysY);
        }
        if (HVConfig.armorHud) drawArmor(client, matrices);
        if (HVConfig.potionHud) drawPotions(client, matrices);
        if (HVConfig.useProgressHud) drawUseProgress(client, matrices);

        matrices.pop();
    }

    private static List<String> mainInfo(MinecraftClient client) {
        List<String> info = new ArrayList<String>();
        info.add("HAPPYVISUAL LEGACY");

        if (HVConfig.fps) info.add("FPS: " + currentFps());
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
        if (HVConfig.totemsHud) info.add("TOTEMS: " + countTotems(client));
        if (HVConfig.worldTimeHud) {
            long time = client.world.getTimeOfDay() % 24000L;
            long hours = (time / 1000L + 6L) % 24L;
            long minutes = (time % 1000L) * 60L / 1000L;
            info.add(String.format("WORLD: %02d:%02d", hours, minutes));
        }
        if (HVConfig.directionHud) {
            info.add("FACING: " + client.player.getHorizontalFacing().toString().toUpperCase());
        }
        if (HVConfig.speedHud) {
            Vec3d velocity = client.player.getVelocity();
            double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
            info.add(String.format("SPEED: %.1f m/s", speed));
        }
        if (HVConfig.heldItemHud) {
            ItemStack held = client.player.getMainHandStack();
            if (held.isEmpty()) {
                info.add("HAND: EMPTY");
            } else {
                String heldName = held.getName().getString();
                if (held.isDamageable()) {
                    int remaining = Math.max(0, held.getMaxDamage() - held.getDamage());
                    heldName += " (" + remaining + "/" + held.getMaxDamage() + ")";
                }
                info.add("HAND: " + heldName);
            }
        }
        return info;
    }

    public static List<Panel> editorPanels(MinecraftClient client) {
        List<Panel> result = new ArrayList<Panel>();
        if (client == null || client.player == null || client.world == null) return result;

        List<String> info = mainInfo(client);
        int mainW = textWidth(client, info) + 16;
        int mainH = info.size() * 11 + 10;
        int mainX = HVConfig.panelX("main", 7);
        int mainY = HVConfig.panelY("main", 7);
        result.add(new Panel("main", "Main HUD", mainX, mainY, mainW, mainH));

        int keysX = HVConfig.panelX("keys", 7);
        int keysY = HVConfig.panelY("keys", mainY + mainH + 7);
        result.add(new Panel("keys", "Keystrokes", keysX, keysY, 92, 52));

        List<String> armor = armorLines(client);
        int armorW = Math.max(112, textWidth(client, armor) + 14);
        int armorH = Math.max(30, armor.size() * 11 + 8);
        int armorX = HVConfig.panelX("armor", scaledWidth(client) - 150);
        int armorY = HVConfig.panelY("armor", 7);
        result.add(new Panel("armor", "Armor HUD", armorX, armorY, armorW, armorH));

        List<String> potions = potionLines(client);
        int potionW = Math.max(112, textWidth(client, potions) + 14);
        int potionH = Math.max(30, potions.size() * 12 + 8);
        int potionX = HVConfig.panelX("potions", 7);
        int potionY = HVConfig.panelY("potions", scaledHeight(client) - potionH - 8);
        result.add(new Panel("potions", "Potion HUD", potionX, potionY, potionW, potionH));

        int useX = HVConfig.panelX("use", (scaledWidth(client) - 132) / 2);
        int useY = HVConfig.panelY("use", scaledHeight(client) - 72);
        result.add(new Panel("use", "Item use timer", useX, useY, 132, 22));
        return result;
    }

    public static final class Panel {
        public final String id;
        public final String title;
        public final int x, y, width, height;

        public Panel(String id, String title, int x, int y, int width, int height) {
            this.id = id;
            this.title = title;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    private static int countTotems(MinecraftClient client) {
        int count = 0;
        for (ItemStack stack : client.player.inventory.main) {
            if (!stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) count += stack.getCount();
        }
        for (ItemStack stack : client.player.inventory.offHand) {
            if (!stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) count += stack.getCount();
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

    private static List<String> armorLines(MinecraftClient client) {
        List<String> lines = new ArrayList<String>();
        if (client.player == null) return lines;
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
        return lines;
    }

    private static void drawArmor(MinecraftClient client, MatrixStack matrices) {
        List<String> lines = armorLines(client);
        if (lines.isEmpty()) return;
        int width = textWidth(client, lines) + 14;
        int height = lines.size() * 11 + 8;
        int x = HVConfig.panelX("armor", scaledWidth(client) - 150);
        int y = HVConfig.panelY("armor", 7);
        panel(matrices, x, y, width, height);
        int textY = y + 5;
        for (String line : lines) {
            draw(client, matrices, line, x + 7, textY, WHITE);
            textY += 11;
        }
    }

    private static List<String> potionLines(MinecraftClient client) {
        List<String> lines = new ArrayList<String>();
        if (client.player == null) return lines;
        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            String name = effect.getEffectType().getName().getString();
            int seconds = Math.max(0, effect.getDuration() / 20);
            lines.add(name + " " + (effect.getAmplifier() + 1) + " ("
                    + (seconds / 60) + ":" + String.format("%02d", seconds % 60) + ")");
        }
        return lines;
    }

    private static void drawPotions(MinecraftClient client, MatrixStack matrices) {
        List<String> lines = potionLines(client);
        if (lines.isEmpty()) return;
        int width = textWidth(client, lines) + 14;
        int height = lines.size() * 12 + 8;
        int x = HVConfig.panelX("potions", 7);
        int y = HVConfig.panelY("potions", scaledHeight(client) - height - 8);
        panel(matrices, x, y, width, height);
        int textY = y + 5;
        for (String line : lines) {
            draw(client, matrices, line, x + 7, textY, MUTED);
            textY += 12;
        }
    }

    private static void drawUseProgress(MinecraftClient client, MatrixStack matrices) {
        if (!client.player.isUsingItem()) return;
        int elapsed = Math.max(0, client.player.getItemUseTime());
        int seconds = elapsed / 20;
        int tenths = (elapsed % 20) / 2;
        String line = "ITEM USE: " + seconds + "." + tenths + "s";
        int width = client.textRenderer.getWidth(line) + 16;
        int x = HVConfig.panelX("use", (scaledWidth(client) - width) / 2);
        int y = HVConfig.panelY("use", scaledHeight(client) - 72);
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
        for (String line : lines) max = Math.max(max, client.textRenderer.getWidth(line));
        return max;
    }

    public static int accent() {
        return ACCENTS[Math.max(0, Math.min(ACCENTS.length - 1, HVConfig.themeIndex))];
    }

    public static void panel(MatrixStack matrices, int x, int y, int width, int height) {
        int alpha = HVConfig.panelAlpha();
        int background = (alpha << 24) | 0x00101420;
        DrawableHelper.fill(matrices, x, y, x + width, y + height, background);
        DrawableHelper.fill(matrices, x, y, x + width, y + 1, accent());
    }

    private static void draw(MinecraftClient client, MatrixStack matrices, String text, int x, int y, int color) {
        client.textRenderer.drawWithShadow(matrices, text, (float) x, (float) y, color);
    }
}
