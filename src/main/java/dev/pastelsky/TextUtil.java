package dev.pastelsky;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

/** Rebuilds components run by run, handling both styles and legacy section-sign codes. */
public final class TextUtil {
    private TextUtil() {}

    private static final String CODES = "0123456789abcdef";
    private static final int[] VANILLA = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    private static final Map<Integer, Integer> PASTEL = Map.ofEntries(
            Map.entry(0x0000AA, 0x8FA8F0), Map.entry(0x00AA00, 0x9BD8A4), Map.entry(0x00AAAA, 0x9AD9D9),
            Map.entry(0xAA0000, 0xE79A9A), Map.entry(0xAA00AA, 0xD3A6E8), Map.entry(0xFFAA00, 0xFFD59E),
            Map.entry(0x5555FF, 0xAEC6FF), Map.entry(0x55FF55, 0xB9F6CA), Map.entry(0x55FFFF, 0xB5F3F8),
            Map.entry(0xFF5555, 0xFFADAD), Map.entry(0xFF55FF, 0xFFBDF0), Map.entry(0xFFFF55, 0xFFF5A8));

    public static int pastel(int rgb) {
        return PASTEL.getOrDefault(rgb, rgb);
    }

    /** Applies restyle to every run of text. Click and hover events survive. */
    public static MutableComponent map(Component source, BiFunction<String, Style, Component> restyle) {
        MutableComponent out = Component.empty();
        source.visit((style, text) -> {
            Style current = style;
            int start = 0;
            for (int i = 0; i + 1 < text.length(); i++) {
                if (text.charAt(i) != '§') continue;
                if (i > start) out.append(restyle.apply(text.substring(start, i), current));
                current = apply(current, style, Character.toLowerCase(text.charAt(i + 1)));
                i++;
                start = i + 1;
            }
            if (start < text.length()) out.append(restyle.apply(text.substring(start), current));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    private static Style apply(Style current, Style base, char code) {
        int color = CODES.indexOf(code);
        if (color >= 0) {
            // A color code also clears bold and friends, but keeps click and hover.
            return base.withColor(TextColor.fromRgb(VANILLA[color]))
                    .withBold(false).withItalic(false).withUnderlined(false)
                    .withStrikethrough(false).withObfuscated(false);
        }
        return switch (code) {
            case 'l' -> current.withBold(true);
            case 'o' -> current.withItalic(true);
            case 'n' -> current.withUnderlined(true);
            case 'm' -> current.withStrikethrough(true);
            case 'k' -> current.withObfuscated(true);
            case 'r' -> base;
            default -> current;
        };
    }

    public static Component literal(String text, Style style) {
        return Component.literal(text).setStyle(style);
    }

    public static Component colored(String text, int rgb) {
        return Component.literal(text).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
    }
}
