package dev.pastelsky;

import dev.pastelsky.core.Parsers;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Damage numbers, chat messages and item rarity colors. All client-side cosmetics. */
public final class Restyle {
    private Restyle() {}

    private static final Map<Entity, Component> STYLED = new WeakHashMap<>();

    public static void damageNumbers(Minecraft mc) {
        if (!Config.get().damage || mc.level == null) return;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof Player || !entity.isInvisible()) continue;
            Component name = entity.getCustomName();
            if (name == null || name == STYLED.get(entity)) continue;
            String plain = Parsers.strip(name.getString()).trim();
            if (!Parsers.isDamage(plain)) continue;
            Component styled = damage(plain, entity.getId());
            entity.setCustomName(styled);
            STYLED.put(entity, styled);
        }
    }

    private static Component damage(String text, int seed) {
        List<Integer> colors = Config.get().damageColors;
        int offset = Math.floorMod(seed, colors.size());
        if (!Parsers.isCrit(text)) return TextUtil.colored(text, colors.get(offset));
        MutableComponent out = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            out.append(TextUtil.colored(String.valueOf(text.charAt(i)), colors.get((offset + i) % colors.size())));
        }
        return out;
    }

    public static Component chat(Component message) {
        String plain = Parsers.strip(message.getString());
        String trimmed = plain.trim();
        if (trimmed.length() > 10 && trimmed.chars().allMatch(c -> c == '▬' || c == '-')) {
            return TextUtil.colored("· ✿ ".repeat(12).trim(), Theme.current().accent & 0xFFFFFF);
        }
        MutableComponent body = TextUtil.map(message, (text, style) -> {
            TextColor color = style.getColor();
            return TextUtil.literal(text, color == null ? style
                    : style.withColor(TextColor.fromRgb(TextUtil.pastel(color.getValue()))));
        });
        String icon = plain.startsWith("Party >") ? "♡ "
                : plain.startsWith("Guild >") ? "✿ "
                : plain.startsWith("From ") || plain.startsWith("To ") ? "✉ "
                : plain.startsWith("Co-op >") ? "❀ "
                : null;
        if (icon == null) return body;
        return Component.empty().append(TextUtil.colored(icon, Theme.current().accent & 0xFFFFFF)).append(body);
    }

    /** Recolors the item name and the rarity line. The rarity line is the last one naming a rarity. */
    public static void tooltip(List<Component> lines) {
        if (!Config.get().rarity) return;
        for (int i = lines.size() - 1; i > 0; i--) {
            String text = Parsers.strip(lines.get(i).getString());
            String rarity = Parsers.rarity(text);
            // Rarity lines are all caps, which skips lore that merely mentions a rarity.
            if (rarity == null || !text.replaceAll("^\\s*a\\s+|\\s+a\\s*$", "").matches("[^a-z]*")) continue;
            Integer rgb = Config.get().rarityColors.get(rarity);
            if (rgb == null) return;
            lines.set(i, recolor(lines.get(i), rgb));
            lines.set(0, recolor(lines.get(0), rgb));
            return;
        }
    }

    private static Component recolor(Component line, int rgb) {
        return TextUtil.map(line, (text, style) -> TextUtil.literal(text, style.withColor(TextColor.fromRgb(rgb))));
    }
}
