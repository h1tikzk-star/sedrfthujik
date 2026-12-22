package ru.happyvisual.legacy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class HappyVisualClient implements ClientModInitializer {
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        HVConfig.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.happyvisual_legacy.menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.happyvisual_legacy"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClickTracker.tick(client);
            while (menuKey.wasPressed()) client.openScreen(new SettingsScreen());
        });
        HudRenderCallback.EVENT.register(HVHud::render);
    }

    private HappyVisualClient() { }
}
