package dev.sugarsky;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class SugarSkyClient implements ClientModInitializer {
    public static final SugarConfig CONFIG = new SugarConfig();

    private static boolean kWasDown;
    private static boolean jWasDown;
    private static boolean lWasDown;

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        SugarHud.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long window = GLFW.glfwGetCurrentContext();
            boolean kDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_K) == GLFW.GLFW_PRESS;
            boolean jDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_J) == GLFW.GLFW_PRESS;
            boolean lDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_L) == GLFW.GLFW_PRESS;

            if (kDown && !kWasDown) {
                CONFIG.hud = !CONFIG.hud;
                CONFIG.save();
                toast("HUD " + (CONFIG.hud ? "enabled" : "hidden"));
            }
            if (jDown && !jWasDown) {
                CONFIG.theme = (CONFIG.theme + 1) % 4;
                CONFIG.save();
                toast("Theme: " + CONFIG.themeName());
            }
            if (lDown && !lWasDown) {
                CONFIG.trackers = !CONFIG.trackers;
                CONFIG.save();
                toast("Trackers " + (CONFIG.trackers ? "enabled" : "hidden"));
            }

            kWasDown = kDown;
            jWasDown = jDown;
            lWasDown = lDown;
            SugarHud.tick();
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) ->
            SugarHud.onMessage(message.getString()));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) ->
            SugarHud.onMessage(message.getString()));
    }

    private static void toast(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(
                Component.literal("§d✦ SugarSky §7» §f" + message), true);
        }
    }

    public static net.minecraft.resources.Identifier id(String path) {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath("sugarsky", path);
    }
}
