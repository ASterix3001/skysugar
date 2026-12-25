package dev.pastelsky;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.pastelsky.core.Fmt;
import dev.pastelsky.core.Parsers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PastelSky implements ClientModInitializer {
    public static final String ID = "pastelsky";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    private static final int RECENT_DROPS = 5;
    private boolean openMenu;
    private int ticks;

    @Override
    public void onInitializeClient() {
        Config.get();

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "hud"),
                (graphics, delta) -> Hud.draw(graphics));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openMenu) {
                openMenu = false;
                mc.gui.setScreen(new MenuScreen());
            }
            if (++ticks % 5 == 0) GameState.update(mc);
            if (GameState.skyblock) Restyle.damageNumbers(mc);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> GameState.reset());

        // Read the original text here, before any restyling happens.
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!overlay && GameState.skyblock) read(message.getString());
            return true;
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) ->
                !overlay && GameState.skyblock && Config.get().chat ? Restyle.chat(message) : message);

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (GameState.skyblock) Restyle.tooltip(lines);
        });

        registerCommands();
    }

    private static void read(String message) {
        String plain = Parsers.strip(message);
        Config c = Config.get();
        Parsers.levelUp(plain).ifPresent(up -> {
            if (!c.levelUp) return;
            Hud.showLevelUp(up);
            Sounds.levelUp();
        });
        Parsers.drop(plain).ifPresent(drop -> {
            if (!c.drops) return;
            record(drop);
            Sounds.drop();
        });
        // Party members' mods announce the mimic in party chat.
        if (plain.startsWith("Party >")) {
            String lower = plain.toLowerCase(Locale.ROOT);
            if (lower.contains("mimic killed") || lower.contains("mimic dead")) GameState.mimic = true;
        }
    }

    private static void record(Parsers.Drop drop) {
        Config c = Config.get();
        String key = drop.tier() + " " + drop.item();
        c.dropCounts.merge(key, 1, Integer::sum);
        c.recentDrops.remove(key);
        c.recentDrops.add(0, key);
        while (c.recentDrops.size() > RECENT_DROPS) c.recentDrops.remove(c.recentDrops.size() - 1);
        Config.save();
    }

    private static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.sendSystemMessage(TextUtil.colored("✿ " + text, Theme.current().accent & 0xFFFFFF));
    }

    private void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                ClientCommands.literal("pastel")
                        .executes(context -> {
                            openMenu = true;
                            return 1;
                        })
                        .then(ClientCommands.literal("test").executes(context -> {
                            Hud.showLevelUp(new Parsers.LevelUp("Farming", "24", "25"));
                            Sounds.levelUp();
                            return 1;
                        }))
                        .then(ClientCommands.literal("mimic").executes(context -> {
                            GameState.mimic = !GameState.mimic;
                            say("Mimic counted: " + GameState.mimic);
                            return 1;
                        }))
                        .then(ClientCommands.literal("drops").executes(context -> {
                            Config c = Config.get();
                            if (c.dropCounts.isEmpty()) say("No drops tracked yet.");
                            c.dropCounts.forEach((key, count) -> say(key + " ×" + count));
                            return 1;
                        }).then(ClientCommands.literal("reset").executes(context -> {
                            Config.get().dropCounts.clear();
                            Config.get().recentDrops.clear();
                            Config.save();
                            say("Drop tracker cleared.");
                            return 1;
                        })))
                        // /pastel damage ffb3c7 a0e7ff ...
                        .then(ClientCommands.literal("damage")
                                .then(ClientCommands.argument("colors", StringArgumentType.greedyString()).executes(context -> {
                                    List<Integer> colors = new ArrayList<>();
                                    for (String part : StringArgumentType.getString(context, "colors").trim().split("\\s+")) {
                                        int rgb = Fmt.hex(part);
                                        if (rgb < 0) {
                                            say("Not a hex color: " + part);
                                            return 0;
                                        }
                                        colors.add(rgb);
                                    }
                                    Config.get().damageColors = colors;
                                    Config.save();
                                    say("Damage colors updated.");
                                    return 1;
                                })))
                        // /pastel rarity ffd59e LEGENDARY
                        .then(ClientCommands.literal("rarity")
                                .then(ClientCommands.argument("hex", StringArgumentType.word())
                                        .then(ClientCommands.argument("name", StringArgumentType.greedyString()).executes(context -> {
                                            int rgb = Fmt.hex(StringArgumentType.getString(context, "hex"));
                                            String name = StringArgumentType.getString(context, "name")
                                                    .trim().toUpperCase(Locale.ROOT);
                                            if (rgb < 0 || !Config.get().rarityColors.containsKey(name)) {
                                                say("Use: /pastel rarity <hex> <rarity>");
                                                return 0;
                                            }
                                            Config.get().rarityColors.put(name, rgb);
                                            Config.save();
                                            say(name + " color updated.");
                                            return 1;
                                        }))))));
    }
}
