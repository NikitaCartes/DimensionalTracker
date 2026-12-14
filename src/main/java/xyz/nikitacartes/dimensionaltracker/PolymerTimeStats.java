//~ resource_location
package xyz.nikitacartes.dimensionaltracker;

//? if polymer {
import eu.pb4.polymer.core.api.other.PolymerStat;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

// "Time Spent In [Dimension]" statistics
public final class PolymerTimeStats {

    // Key: the dimension key of the config, for example "the_nether" or "mymod_arena".
    private static final Map<String, Stat<Identifier>> STATS = new HashMap<>();
    private static final Map<ResourceKey<Level>, Stat<Identifier>> BY_LEVEL = new HashMap<>();

    private PolymerTimeStats() {
    }

    // The stat registry freezes before the worlds load, so mod init registers statistics before that
    public static void register(Properties properties) {
        Set<String> dims = new HashSet<>();
        for (String key : properties.stringPropertyNames()) {
            String[] parts = key.split("\\.");
            if (parts.length == 2) {
                dims.add(parts[0]);
            }
        }
        for (String dim : dims) {
            String name = properties.getProperty(dim + ".name", dim);
            try {
                Identifier id = PolymerStat.registerStat(id("time_" + dim), Component.literal("Time in " + name), StatFormatter.TIME);
                // Keep the returned instance: the stat registry compares identifiers by reference.
                STATS.put(dim, Stats.CUSTOM.get(id));
            } catch (RuntimeException | LinkageError e) {
                DimensionalTracker.LOGGER.warn("[DimensionalTracker] Failed to register time statistic for dimension '{}'", dim, e);
            }
        }
        DimensionalTracker.LOGGER.info("[DimensionalTracker] DimensionalTracker time statistics registered for {}", STATS.keySet());
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ResourceKey<Level> level = player.level().dimension();
            Stat<Identifier> stat = BY_LEVEL.get(level);
            if (stat == null && !BY_LEVEL.containsKey(level)) {
                stat = STATS.get(DimensionalTracker.sanitizeDimension(level.identifier()));
                BY_LEVEL.put(level, stat);
            }
            if (stat != null) {
                player.awardStat(stat);
            }
        }
    }

    // The static factory arrived in 1.21; before that the constructor is public.
    private static Identifier id(String path) {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath("dimensionaltracker", path);
        //?} else {
        /*return Identifier.tryBuild("dimensionaltracker", path);
        *///?}
    }
}
//?}
