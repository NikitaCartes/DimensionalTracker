package xyz.nikitacartes.dimensionaltracker.mixin;

import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.PlayerTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import xyz.nikitacartes.dimensionaltracker.DimensionalTracker;

import static xyz.nikitacartes.dimensionaltracker.DimensionalTracker.enableTeams;

@Mixin(value = Scoreboard.class)
public class ScoreboardMixin {

    @Inject(method = "removePlayerTeam(Lnet/minecraft/world/scores/PlayerTeam;)V", at = @At("HEAD"))
    private void dimensionalTracker$onRemoveTeam(PlayerTeam team, CallbackInfo ci) {
        if (!enableTeams) return;
        DimensionalTracker.queueAll(team.getPlayers());
    }

    @Inject(method = "addPlayerToTeam(Ljava/lang/String;Lnet/minecraft/world/scores/PlayerTeam;)Z", at = @At("RETURN"))
    private void dimensionalTracker$onAddPlayerReturn(String playerName, PlayerTeam team, CallbackInfoReturnable<Boolean> cir) {
        if (!enableTeams) return;
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            DimensionalTracker.dequeuePlayer(playerName);
        }
    }

    @Inject(method = "removePlayerFromTeam(Ljava/lang/String;Lnet/minecraft/world/scores/PlayerTeam;)V", at = @At("HEAD"))
    private void dimensionalTracker$onRemoveFromTeamWithTeam(String playerName, PlayerTeam team, CallbackInfo ci) {
        if (!enableTeams) return;
        if (!team.getName().startsWith("dimTracker.")) {
            DimensionalTracker.queuePlayer(playerName);
        }
    }
}
