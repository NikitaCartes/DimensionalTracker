//~ resource_location
//~ placeholder_register
package xyz.nikitacartes.dimensionaltracker;

// eu.pb4 placeholder-api is Fabric-only and has no build for every Minecraft version, so
// this whole class is excluded unless the node declares a placeholder_version.
//? if placeholders {
import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.PlaceholderResult;
import eu.pb4.placeholders.api.Placeholders;
import net.minecraft.resources.Identifier;

import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TrackerPlaceholders {

    private static final Logger LOGGER = LoggerFactory.getLogger("DimensionalTracker");

    private static final ConcurrentHashMap<String, PlaceHoldersTags> placeholdersTags = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, String> lastDimensionKey = new ConcurrentHashMap<>();
    private static boolean registered = false;

    static String sanitize(String namespace, String path) {
        String p = path.replace('/', '_');
        if ("minecraft".equals(namespace)) {
            return p;
        }
        return namespace + "_" + p;
    }

    private static String sanitize(Identifier id) {
        return sanitize(id.getNamespace(), id.getPath());
    }

    private static String sanitizeKey(String raw) {
        return raw.replace(':', '_').replace('/', '_');
    }

    public static void updatePlayerDimension(UUID uuid, Identifier id) {
        if (uuid == null || id == null) return;
        lastDimensionKey.put(uuid, sanitize(id));
    }

    private static PlaceHoldersTags getTagsForPlayer(Player player) {
        UUID uuid = player.getUUID();
        String cached = lastDimensionKey.get(uuid);
        if (cached != null) {
            PlaceHoldersTags t = placeholdersTags.get(cached);
            if (t != null) return t;
        }
        try {
            MinecraftServer srv = player.level().getServer();
            if (srv != null && !srv.isSameThread()) {
                return null;
            }
            Identifier dimId = player.level().dimension().identifier();
            String dim = sanitize(dimId);
            PlaceHoldersTags tags = placeholdersTags.get(dim);
            if (tags == null) {
                String fallback = dimId.getPath().replace('/', '_');
                tags = placeholdersTags.get(fallback);
            }
            if (tags != null) {
                // Populate cache for future off-thread reads
                lastDimensionKey.put(uuid, dim);
            }
            return tags;
        } catch (Exception e) {
            LOGGER.debug("[DimensionalTracker] Failed to resolve dimension tags off-thread for {}", uuid, e);
            return null;
        }
    }

    public static void loadValue(Properties properties ) {
        placeholdersTags.clear();
        for (String key : properties.stringPropertyNames()) {
            if (key.equals("enable-teams") || key.equals("enable-placeholders") || key.equals("enable-time-stats")) {
                continue;
            }
            String[] parts = key.split("\\.");
            if (parts.length != 2) {
                LOGGER.warn("[DimensionalTracker] Ignoring invalid placeholder config key '{}', expected '<dimension>.<id|name|color>'", key);
                continue;
            }
            String dimRaw = parts[0];
            String suffix = parts[1];
            String dimKey = sanitizeKey(dimRaw);
            if (dimKey.isEmpty()) {
                LOGGER.warn("[DimensionalTracker] Ignoring placeholder config with empty dimension key '{}'", key);
                continue;
            }
            String value = properties.getProperty(key);
            if (value == null) {
                LOGGER.warn("[DimensionalTracker] Ignoring placeholder config key '{}' with null value", key);
                continue;
            }
            if (value.isEmpty() && "color".equals(suffix)) {
                LOGGER.warn("[DimensionalTracker] Empty color for dimension '{}' in key '{}', keeping default #FFFFFF", dimKey, key);
                continue;
            }
            if ("color".equals(suffix) && !value.matches("^#[0-9a-fA-F]{6}$")) {
                LOGGER.warn("[DimensionalTracker] Invalid color '{}' for dimension '{}' (key '{}'), expected #RRGGBB, storing anyway", value, dimKey, key);
            }
            PlaceHoldersTags tags = placeholdersTags.get(dimKey);
            if (tags == null) {
                tags = new PlaceHoldersTags();
            }
            switch (suffix) {
                case "id":
                    tags.setId(value);
                    break;
                case "name":
                    tags.setName(value);
                    break;
                case "color":
                    tags.setColor(value);
                    break;
                default:
                    LOGGER.warn("[DimensionalTracker] Ignoring unknown placeholder suffix '{}' in key '{}'", suffix, key);
                    continue;
            }
            placeholdersTags.put(dimKey, tags);
        }
        registerPlaceholders();
    }

    // The static factory arrived in 1.21; before that the constructor is public.
    private static Identifier id(String path) {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath("dimensional-tracker", path);
        //?} else {
        /*return Identifier.tryBuild("dimensional-tracker", path);
        *///?}
    }

    public static void registerPlaceholders() {
        if (registered) return;
        registered = true;
        Placeholders.registerCommon(id("dimension_color"), (ctx, arg) -> resolve(ctx, t -> t.color, "#FFFFFF"));
        Placeholders.registerCommon(id("dimension_name"), (ctx, arg) -> resolve(ctx, t -> t.name, ""));
        Placeholders.registerCommon(id("dimension_id"), (ctx, arg) -> resolve(ctx, t -> t.id, ""));
    }

    private static PlaceholderResult resolve(PlaceholderContext ctx, java.util.function.Function<PlaceHoldersTags, String> pick, String def) {
        if (!ctx.hasPlayer()) return PlaceholderResult.invalid("No player!");
        try {
            PlaceHoldersTags tags = getTagsForPlayer(ctx.player());
            if (tags == null) return PlaceholderResult.invalid("No tags found for this dimension!");
            String v = pick.apply(tags);
            if (v == null || v.isEmpty()) v = def;
            return PlaceholderResult.value(v);
        } catch (Exception e) {
            LOGGER.warn("[DimensionalTracker] Failed to resolve placeholder", e);
            return PlaceholderResult.invalid("Error");
        }
    }

    private static class PlaceHoldersTags {
        String id;
        String name;
        String color;

        public PlaceHoldersTags() {
            this.id = "";
            this.name = "";
            this.color = "#FFFFFF";
        }

        public void setId(String id) {
            if (id == null) return;
            this.id = id;
        }

        public void setName(String name) {
            if (name == null) return;
            this.name = name;
        }

        public void setColor(String color) {
            if (color == null || color.isEmpty()) return;
            this.color = color;
        }

    }

}
//?}
