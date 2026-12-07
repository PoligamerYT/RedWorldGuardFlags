package de.redstoneworld.redworldguardflags.util;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class RegistrySelectors {
    private static final com.google.common.cache.LoadingCache<String, Optional<Pattern>> PATTERNS =
            CacheBuilder.newBuilder().maximumSize(512).build(CacheLoader.from(RegistrySelectors::compile));

    private RegistrySelectors() { }

    public static boolean matchesBlock(Set<String> selectors, Block block) {
        var material = block.getType();
        if (selectors == null || selectors.isEmpty()) return false;
        // CraftBlockData serializes the underlying registry key, including Forge blocks.
        String blockData = block.getBlockData().getAsString();
        int state = blockData.indexOf('[');
        String id = state < 0 ? blockData : blockData.substring(0, state);
        return matches(selectors, id, material.name(), material, Material.class, Tag.REGISTRY_BLOCKS);
    }

    public static boolean matchesEntity(Set<String> selectors, Entity entity) {
        if (selectors == null || selectors.isEmpty()) return false;
        var type = entity.getType();
        // Arclight fills in Bukkit's EntityType key from the native entity registry.
        String id = type == EntityType.UNKNOWN ? "" : type.getKey().toString();
        return matches(selectors, id, type.name(), type, EntityType.class, Tag.REGISTRY_ENTITY_TYPES);
    }

    private static <T extends Keyed> boolean matches(Set<String> selectors, String id, String legacyName,
                                                      T target, Class<T> type, String tagRegistry) {
        for (var input : selectors) {
            String selector = input.trim();
            if (selector.isEmpty()) continue;
            if (selector.startsWith("#") || selector.startsWith("tag=")) {
                if (matchesTag(selector, target, type, tagRegistry)) return true;
            } else if (matchesName(selector, id, legacyName)) {
                return true;
            }
        }
        return false;
    }

    static boolean matchesName(String selector, String id, String legacyName) {
        if (selector.startsWith("r=") || selector.contains("*")) {
            return PATTERNS.getUnchecked(selector).map(pattern -> pattern.matcher(id).matches()
                    || pattern.matcher(legacyName).matches()).orElse(false);
        }
        return selector.equalsIgnoreCase(id) || selector.equalsIgnoreCase(legacyName)
                || id.equalsIgnoreCase("minecraft:" + selector);
    }

    private static Optional<Pattern> compile(String selector) {
        try {
            if (selector.startsWith("r=")) return Optional.of(Pattern.compile(selector.substring(2)));
            String[] pieces = selector.toLowerCase(Locale.ROOT).split("\\*", -1);
            for (int i = 0; i < pieces.length; i++) pieces[i] = Pattern.quote(pieces[i]);
            return Optional.of(Pattern.compile(String.join(".*", pieces), Pattern.CASE_INSENSITIVE));
        } catch (PatternSyntaxException invalid) {
            return Optional.empty();
        }
    }

    private static <T extends Keyed> boolean matchesTag(String selector, T target, Class<T> type, String registry) {
        var key = NamespacedKey.fromString(selector.substring(selector.startsWith("#") ? 1 : 4).toLowerCase(Locale.ROOT));
        if (key == null) return false;
        var tag = Bukkit.getTag(registry, key, type);
        if (tag == null && registry.equals(Tag.REGISTRY_BLOCKS)) tag = Bukkit.getTag(Tag.REGISTRY_ITEMS, key, type);
        return tag != null && tag.isTagged(target);
    }

    public static boolean hasSelectors(Set<String> selectors) {
        return selectors != null && !selectors.isEmpty();
    }
}
