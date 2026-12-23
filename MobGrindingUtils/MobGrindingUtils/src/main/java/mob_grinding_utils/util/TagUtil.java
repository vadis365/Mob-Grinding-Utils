package mob_grinding_utils.util;

import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.TagKey;

public class TagUtil {
    public static <T> boolean is(RegistryAccess registryAccess, TagKey<T> tagKey, T entry) {
        return registryAccess.lookup(tagKey.registry())
                .flatMap($ -> $.get(tagKey))
                .map($ -> $.stream().anyMatch(holder -> holder.value().equals(entry)))
                .orElse(false);
    }
}
