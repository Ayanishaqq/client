
Java

package com.nebula.overlay.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class NebulaOverlayMod implements ClientModInitializer {
    public static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        // Load per-instance config if present
        Path cfg = Path.of(System.getProperty("user.home"), ".nebula", "overlay.json");
        enabled = Files.exists(cfg);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Toggle sprint/sneak, zoom keys, etc. Off by default, read from config file.
        });

        HudRenderCallback.EVENT.register((MatrixStack matrices, float tickDelta) -> {
            if (!enabled) return;
            drawHud(matrices);
        });
    }

    private void drawHud(MatrixStack matrices) {
        var mc = MinecraftClient.getInstance();
        int fps = mc.getCurrentFps();
        // Very minimal HUD sample: render FPS at top-left
        String text = "Nebula HUD | FPS: " + fps;
        mc.textRenderer.draw(matrices, text, 6, 6, new Color(0, 255, 200).getRGB());
        // TODO: read overlay components config and render accordingly: CPS, coords, minimap, etc.
    }
}
