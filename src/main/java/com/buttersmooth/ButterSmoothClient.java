package com.buttersmooth;

import com.buttersmooth.config.ButterSmoothConfig;
import com.buttersmooth.core.SmoothingEngine;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ButterSmoothClient implements ClientModInitializer {
    public static final String MOD_ID = "buttersmooth";
    public static ButterSmoothConfig CONFIG;

    private static KeyBinding toggleKey;
    private static KeyBinding presetKey;

    @Override
    public void onInitializeClient() {
        CONFIG = ButterSmoothConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.buttersmooth.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F9,
                "category.buttersmooth"
        ));

        presetKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.buttersmooth.preset",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F10,
                "category.buttersmooth"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                SmoothingEngine.reset();
                return;
            }
            while (toggleKey.wasPressed()) {
                CONFIG.enabled = !CONFIG.enabled;
                CONFIG.save();
                sendHudMessage(client, "ButterSmooth: " + (CONFIG.enabled ? "ON (" + CONFIG.preset + ")" : "OFF"));
            }
            while (presetKey.wasPressed()) {
                CONFIG.applyPreset(CONFIG.preset.next());
                sendHudMessage(client, "ButterSmooth Preset: " + CONFIG.preset);
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("buttersmooth")
                        .then(ClientCommandManager.literal("toggle").executes(ctx -> {
                            CONFIG.enabled = !CONFIG.enabled;
                            CONFIG.save();
                            ctx.getSource().sendFeedback(Text.literal(
                                    "ButterSmooth: " + (CONFIG.enabled ? "ON" : "OFF")
                            ));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("status").executes(ctx -> {
                            ctx.getSource().sendFeedback(Text.literal(String.format(
                                    "ButterSmooth [%s] | Preset: %s | Est. FPS: %.0f",
                                    CONFIG.enabled ? "ON" : "OFF",
                                    CONFIG.preset,
                                    SmoothingEngine.getEstimatedFps()
                            )));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("preset")
                                .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String raw = StringArgumentType.getString(ctx, "name").toUpperCase();
                                            try {
                                                ButterSmoothConfig.Preset p = ButterSmoothConfig.Preset.valueOf(raw);
                                                CONFIG.applyPreset(p);
                                                ctx.getSource().sendFeedback(Text.literal("ButterSmooth Preset set to: " + p));
                                                return 1;
                                            } catch (IllegalArgumentException e) {
                                                ctx.getSource().sendError(Text.literal(
                                                        "Unknown preset. Use: SUBTLE, BALANCED, CINEMATIC, LOW_FPS_BOOST"
                                                ));
                                                return 0;
                                            }
                                        })
                                )
                        )
                )
        );
    }

    private static void sendHudMessage(MinecraftClient client, String msg) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(msg), true);
        }
    }
}
