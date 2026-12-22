package ru.happyvisual.legacy;

import net.minecraft.client.MinecraftClient;

public final class HVEffects {
    private HVEffects() { }

    public static void tick(MinecraftClient client) {
        if (client == null || client.options == null) return;

        if (HVConfig.fullBright) {
            if (HVConfig.restoreGamma < 0.0) {
                HVConfig.restoreGamma = client.options.gamma;
                HVConfig.save();
            }
            if (client.options.gamma < 15.9) {
                client.options.gamma = 16.0;
            }
        } else if (HVConfig.restoreGamma >= 0.0) {
            client.options.gamma = HVConfig.restoreGamma;
            HVConfig.restoreGamma = -1.0;
            HVConfig.save();
        }
    }
}
