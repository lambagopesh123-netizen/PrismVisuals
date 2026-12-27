
package com.example.prismvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class PrismVisuals implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static boolean menuOpen = false;
    private static boolean hudEnabled = true;
    private static boolean coordinates = true;
    private static boolean keystrokes = true;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.prism_visuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("prismvisuals", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                menuOpen = !menuOpen;

                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Prism Visuals: " +
                                    (menuOpen ? "open" : "closed")),
                            true
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.options.hudHidden) {
                return;
            }

            render(drawContext, client);
        });
    }

    private static void render(DrawContext ctx, MinecraftClient client) {
        final int purple = 0xFFB66CFF;

        if (hudEnabled) {
            ctx.fill(8, 8, 154, 48, 0xC910101D);
            ctx.fill(8, 8, 154, 10, purple);

            ctx.drawText(
                    client.textRenderer,
                    "PRISM VISUALS",
                    16, 16,
                    0xFFFFFFFF,
                    false
            );

            ctx.drawText(
                    client.textRenderer,
                    "FPS  " + client.getCurrentFps(),
                    16, 30,
                    0xFFDCC8FF,
                    false
            );

            if (coordinates) {
                String xyz = String.format(
                        "XYZ  %.1f / %.1f / %.1f",
                        client.player.getX(),
                        client.player.getY(),
                        client.player.getZ()
                );

                ctx.drawText(
                        client.textRenderer,
                        xyz,
                        8, 54,
                        0xFFFFFFFF,
                        true
                );
            }
        }

        if (keystrokes) {
            int x = 8;
            int y = client.getWindow().getScaledHeight() - 55;

            drawKey(ctx, client, x + 20, y, "W",
                    client.options.forwardKey.isPressed());

            drawKey(ctx, client, x, y + 18, "A",
                    client.options.leftKey.isPressed());

            drawKey(ctx, client, x + 20, y + 18, "S",
                    client.options.backKey.isPressed());

            drawKey(ctx, client, x + 40, y + 18, "D",
                    client.options.rightKey.isPressed());
        }

        if (menuOpen) {
            drawMenu(ctx, client);
        }
    }

    private static void drawKey(
            DrawContext ctx,
            MinecraftClient client,
            int x,
            int y,
            String label,
            boolean down
    ) {
        ctx.fill(
                x, y, x + 18, y + 16,
                down ? 0xFF7136A8 : 0xD91A1824
        );

        ctx.drawStrokedRectangle(
                x, y, 18, 16,
                0xFFB66CFF
        );

        int width = client.textRenderer.getWidth(label);

        ctx.drawText(
                client.textRenderer,
                label,
                x + (18 - width) / 2,
                y + 4,
                0xFFFFFFFF,
                false
        );
    }

    private static void drawMenu(
            DrawContext ctx,
            MinecraftClient client
    ) {
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;

        int x = cx - 115;
        int y = cy - 82;

        ctx.fill(x, y, x + 230, y + 164, 0xF00D0C16);
        ctx.fill(x, y, x + 230, y + 3, 0xFFB66CFF);

        ctx.drawStrokedRectangle(
                x, y, 230, 164,
                0xFF8150B8
        );

        ctx.drawText(
                client.textRenderer,
                "PRISM  /  VISUAL SETTINGS",
                x + 12, y + 12,
                0xFFFFFFFF,
                false
        );

        ctx.drawText(
                client.textRenderer,
                "RIGHT SHIFT  -  close menu",
                x + 12, y + 30,
                0xFFCDB9E5,
                false
        );

        drawSetting(ctx, client, x + 12, y + 58,
                "HUD", hudEnabled);

        drawSetting(ctx, client, x + 12, y + 80,
                "Coordinates", coordinates);

        drawSetting(ctx, client, x + 12, y + 102,
                "Keystrokes", keystrokes);

        ctx.drawText(
                client.textRenderer,
                "Display-only visual HUD",
                x + 12, y + 137,
                0xFFCDB9E5,
                false
        );
    }

    private static void drawSetting(
            DrawContext ctx,
            MinecraftClient client,
            int x,
            int y,
            String name,
            boolean enabled
    ) {
        ctx.drawText(
                client.textRenderer,
                name,
                x, y,
                0xFFF2EAF8,
                false
        );

        ctx.drawText(
                client.textRenderer,
                enabled ? "[ ON ]" : "[ OFF ]",
                x + 150, y,
                enabled ? 0xFFB66CFF : 0xFF888888,
                false
        );
    }
}
