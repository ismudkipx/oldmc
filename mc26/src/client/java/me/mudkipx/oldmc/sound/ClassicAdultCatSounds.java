package me.mudkipx.oldmc.sound;

import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class ClassicAdultCatSounds {
    private static final Map<Identifier, Identifier> SOUNDS = buildReplacements();

    private ClassicAdultCatSounds() {}

    public static Identifier replacement(Identifier original) {
        return SOUNDS.getOrDefault(original, original);
    }

    private static Map<Identifier, Identifier> buildReplacements() {
        var sounds = new HashMap<Identifier, Identifier>();
        for (String action : new String[]{"ambient", "beg_for_food", "death", "eat", "hiss", "hurt", "purr", "purreow", "stray_ambient"}) {
            sounds.put(Identifier.withDefaultNamespace("entity.cat_royal." + action),
                    Identifier.withDefaultNamespace("entity.cat." + action));
        }
        return Map.copyOf(sounds);
    }
}
