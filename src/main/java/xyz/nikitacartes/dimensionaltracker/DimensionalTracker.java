//~ resource_location
package xyz.nikitacartes.dimensionaltracker;

//? if fabric {
import net.fabricmc.api.ModInitializer;
//? if >=26 {
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
//?} else {
/*import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
*///?}
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
//?} elif neoforge {
/*import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
*///?} else {
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
*///?}

import net.minecraft.resources.Identifier;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
//? if >=26.2 {
import java.util.Optional;
import net.minecraft.world.scores.TeamColor;
//?} else {
/*import net.minecraft.ChatFormatting;
*///?}

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//? if fabric {
public class DimensionalTracker implements ModInitializer {
//?} else {
/*@net.neoforged.fml.common.Mod("dimensionaltracker")
public class DimensionalTracker {
*///?}

    public static final Logger LOGGER = LoggerFactory.getLogger("DimensionalTracker");

    private static final Set<String> playerCache = ConcurrentHashMap.newKeySet();

    public static Set<String> getPlayerCache() {
        return playerCache;
    }

    public static void queuePlayer(String name) {
        if (name != null) playerCache.add(name);
    }

    public static void dequeuePlayer(String name) {
        if (name != null) playerCache.remove(name);
    }

    public static void queueAll(Collection<String> names) {
        if (names == null) return;
        for (String n : names) {
            if (n != null) playerCache.add(n);
        }
    }

    public static boolean enableTeams = true;
    public static boolean enablePlaceholders = false;

    private static Path gameDir() {
        //? if fabric {
        return FabricLoader.getInstance().getGameDir();
        //?} else
        /*return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get();*/
    }

    static String sanitizeDimension(String namespace, String path) {
        String p = path.replace('/', '_');
        if ("minecraft".equals(namespace)) {
            return p;
        }
        return namespace + "_" + p;
    }

    static String sanitizeDimension(Identifier id) {
        return sanitizeDimension(id.getNamespace(), id.getPath());
    }

    public void init() {
        Path gameDirectory = gameDir();
        Properties properties = new Properties();
        Path file = gameDirectory.resolve("config").resolve("DimensionalTracker.properties");
        boolean configExistedBefore = Files.exists(file);
        try {
            if (!configExistedBefore) {
                Files.createDirectories(file.getParent());
                try (InputStream in = getClass().getResourceAsStream("/DimensionalTracker.properties")) {
                    if (in != null) {
                        Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
                    } else {
                        LOGGER.warn("[DimensionalTracker] Default DimensionalTracker.properties resource missing; creating empty config at {}", file);
                    }
                }
            }
            try (InputStream fis = new FileInputStream(file.toFile())) {
                properties.load(fis);
            }
        } catch (IOException e) {
            LOGGER.warn("[DimensionalTracker] Failed to load DimensionalTracker.properties, using defaults", e);
        } catch (Exception e) {
            LOGGER.warn("[DimensionalTracker] Unexpected error loading DimensionalTracker.properties, using defaults", e);
        }
        String enableTeamsRaw = properties.getProperty("enable-teams", "true");
        enableTeams = "true".equalsIgnoreCase(enableTeamsRaw);
        if (!"true".equalsIgnoreCase(enableTeamsRaw) && !"false".equalsIgnoreCase(enableTeamsRaw)) {
            LOGGER.warn("[DimensionalTracker] Invalid enable-teams value '{}', expected true/false, disabling teams", enableTeamsRaw);
            enableTeams = false;
        }
        //? if placeholders {
        String enablePlaceholdersRaw = properties.getProperty("enable-placeholders", "true");
        boolean wantsPlaceholders = "true".equalsIgnoreCase(enablePlaceholdersRaw);
        if (!"true".equalsIgnoreCase(enablePlaceholdersRaw) && !"false".equalsIgnoreCase(enablePlaceholdersRaw)) {
            LOGGER.warn("[DimensionalTracker] Invalid enable-placeholders value '{}', expected true/false", enablePlaceholdersRaw);
            wantsPlaceholders = false;
        }
        boolean hasPlaceholderApi = FabricLoader.getInstance().isModLoaded("placeholder-api");
        enablePlaceholders = wantsPlaceholders && hasPlaceholderApi;
        if (wantsPlaceholders && !hasPlaceholderApi) {
            LOGGER.warn("[DimensionalTracker] enable-placeholders=true but placeholder-api not present on Fabric; placeholders disabled");
        }
        //?} else {
        /*String enablePlaceholdersRaw = properties.getProperty("enable-placeholders", "true");
        if ("true".equalsIgnoreCase(enablePlaceholdersRaw)) {
            LOGGER.info("[DimensionalTracker] placeholders disabled on this loader (Fabric-only); enable-placeholders=true ignored");
        }
        *///?}

        if (enableTeams) {
            registerTeamEvents();
        } else {
            LOGGER.info("[DimensionalTracker] DimensionalTracker teams disabled (enable-teams=false) - existing dimTracker.* teams retained; remove manually via /team remove if desired");
        }

        //? if polymer {
        String enableTimeStatsRaw = properties.getProperty("enable-time-stats", "true");
        boolean wantsTimeStats = "true".equalsIgnoreCase(enableTimeStatsRaw);
        if (!wantsTimeStats && !"false".equalsIgnoreCase(enableTimeStatsRaw)) {
            LOGGER.warn("[DimensionalTracker] Invalid enable-time-stats value '{}', expected true/false, disabling time stats", enableTimeStatsRaw);
        }
        if (wantsTimeStats && FabricLoader.getInstance().isModLoaded("polymer-core")) {
            PolymerTimeStats.register(properties);
            ServerTickEvents.END_SERVER_TICK.register(PolymerTimeStats::tick);
        } else if (wantsTimeStats) {
            LOGGER.info("[DimensionalTracker] enable-time-stats=true but polymer-core not present; time stats disabled");
        }
        //?} else {
        /*if ("true".equalsIgnoreCase(properties.getProperty("enable-time-stats", "true"))) {
            LOGGER.info("[DimensionalTracker] time stats disabled on this loader (require polymer-core, Fabric-only); enable-time-stats=true ignored");
        }
        *///?}

        //? if placeholders {
        if (enablePlaceholders) {
            TrackerPlaceholders.loadValue(properties);
        }
        //?}
    }

    private void registerTeamEvents() {
        //? if fabric {
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        ServerPlayConnectionEvents.JOIN.register((netHandler, packetSender, server) -> queuePlayer(netHandler.getPlayer().getScoreboardName()));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> queuePlayer(newPlayer.getScoreboardName()));
        //? if >=26 {
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, fromWorld, toWorld) -> queuePlayer(player.getScoreboardName()));
        //?} else {
        /*ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, fromWorld, toWorld) -> queuePlayer(player.getScoreboardName()));
        *///?}
        //?} elif neoforge {
        /*NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> onServerTick(event.getServer()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> queuePlayer(event.getEntity().getScoreboardName()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> queuePlayer(event.getEntity().getScoreboardName()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> queuePlayer(event.getEntity().getScoreboardName()));
        *///?} else {
        /*MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                onServerTick(event.getServer());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> queuePlayer(event.getEntity().getScoreboardName()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> queuePlayer(event.getEntity().getScoreboardName()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> queuePlayer(event.getEntity().getScoreboardName()));
        *///?}
    }

    //? if fabric {
    @Override
    public void onInitialize() {
        init();
    }
    //?} else {
    /*public DimensionalTracker() {
        init();
    }
    *///?}

    private void onServerTick(MinecraftServer server) {
        if (playerCache.isEmpty()) {
            return;
        }
        Set<String> temp = new HashSet<>(playerCache);
        playerCache.clear();
        for (String playerName : temp) {
            try {
                ServerPlayer player = server.getPlayerList().getPlayerByName(playerName);
                if (player != null) {
                    ServerScoreboard scoreboard = server.getScoreboard();
                    PlayerTeam playerTeam = scoreboard.getPlayersTeam(playerName);
                    //? if placeholders {
                    if (enablePlaceholders) {
                        try {
                            TrackerPlaceholders.updatePlayerDimension(player.getUUID(), ((Entity) (Object) player).level().dimension().identifier());
                        } catch (Exception ignored) {}
                    }
                    //?}
                    if (playerTeam == null || playerTeam.getName().startsWith("dimTracker.")) {
                        String suffix = sanitizeDimension(((Entity) (Object) player).level().dimension().identifier());
                        String teamName = "dimTracker." + suffix;
                        PlayerTeam team = scoreboard.getPlayerTeam(teamName);
                        if (team == null) {
                            try {
                                team = ensureTeam(scoreboard, teamName);
                                LOGGER.info("[DimensionalTracker] Recreated missing dimTracker team {}", teamName);
                            } catch (Exception e) {
                                LOGGER.warn("[DimensionalTracker] Failed to recreate team {}", teamName, e);
                                team = null;
                            }
                        }
                        if (team != null) {
                            scoreboard.addPlayerToTeam(playerName, team);
                        } else if (playerTeam != null) {
                            PlayerTeam current = scoreboard.getPlayersTeam(playerName);
                            if (current != null && current == playerTeam) {
                                try {
                                    scoreboard.removePlayerFromTeam(playerName, playerTeam);
                                } catch (IllegalStateException e) {
                                    // stale team reference, re-queue for next tick
                                    queuePlayer(playerName);
                                    LOGGER.debug("[DimensionalTracker] Stale team remove for {} re-queued", playerName);
                                }
                            } else if (current != null) {
                                // team changed externally, re-queue
                                queuePlayer(playerName);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("[DimensionalTracker] Error processing playerCache entry {}", playerName, e);
            }
        }
    }

    private static PlayerTeam ensureTeam(Scoreboard scoreboard, String name) {
        PlayerTeam existing = scoreboard.getPlayerTeam(name);
        if (existing != null) return existing;
        PlayerTeam t = scoreboard.addPlayerTeam(name);
        setTeamColor(t, name);
        return t;
    }

    private static void setTeamColor(PlayerTeam team, String name) {
        try {
            if ("dimTracker.overworld".equals(name)) {
                //? if >=26.2 {
                team.setColor(Optional.of(TeamColor.DARK_GREEN));
                //?} else {
                /*team.setColor(ChatFormatting.DARK_GREEN);
                *///?}
            } else if ("dimTracker.the_nether".equals(name)) {
                //? if >=26.2 {
                team.setColor(Optional.of(TeamColor.DARK_RED));
                //?} else {
                /*team.setColor(ChatFormatting.DARK_RED);
                *///?}
            } else if ("dimTracker.the_end".equals(name)) {
                //? if >=26.2 {
                team.setColor(Optional.of(TeamColor.DARK_PURPLE));
                //?} else {
                /*team.setColor(ChatFormatting.DARK_PURPLE);
                *///?}
            }
        } catch (Exception e) {
            LOGGER.warn("[DimensionalTracker] Failed to update color for team {}", name, e);
        }
    }

}
