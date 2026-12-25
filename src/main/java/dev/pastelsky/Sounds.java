package dev.pastelsky;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Original chimes shipped with the mod; a resource pack can override them. */
public final class Sounds {
    private Sounds() {}

    public static void levelUp() { play("levelup"); }
    public static void drop() { play("drop"); }
    public static void score() { play("score"); }
    public static void click() { play("click"); }

    private static void play(String name) {
        Config c = Config.get();
        if (!c.sounds) return;
        SoundEvent event = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(PastelSky.ID, name));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0f, c.volume));
    }
}
