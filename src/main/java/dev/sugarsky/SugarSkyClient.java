package dev.sugarsky;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class SugarSkyClient implements ClientModInitializer {
    public static final SugarConfig CONFIG = new SugarConfig();

    private KeyMapping toggleHud;
    private KeyMapping cycleTheme;
    private KeyMapping toggleTrackers;

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        SugarHud.register();

        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.sugarsky.toggle_hud", GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        cycleTheme = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.sugarsky.cycle_theme", GLFW.GLFW_KEY_J, KeyMapping.Category.MISC));
        toggleTrackers = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.sugarsky.toggle_trackers", GLFW.GLFW_KEY_UNKNOWN, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.consumeClick()) {
                CONFIG.hud = !CONFIG.hud;
                CONFIG.save();
                toast("HUD " + (CONFIG.hud ? "enabled" : "hidden"));
            }
            while (cycleTheme.consumeClick()) {
                CONFIG.theme = (CONFIG.theme + 1) % 4;
                CONFIG.save();
                toast("Theme: " + CONFIG.themeName());
            }
            while (toggleTrackers.consumeClick()) {
                CONFIG.trackers = !CONFIG.trackers;
                CONFIG.save();
                toast("Trackers " + (CONFIG.trackers ? "enabled" : "hidden"));
            }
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
