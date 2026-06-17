package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.CompletableFuture

class AllyChatCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    companion object {
        val toggledPlayers = mutableMapOf<UUID, Team>()
    }

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("chat") {
            argument("team", TeamArgument()) {
                suggests(::allySuggests)
                executes(::toggle)
                argument("message", StringArgumentType.greedyString()) {
                    executes(::message)
                }
            }
        }
    }

    fun allySuggests(ctx: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        val player = ctx.source.sender
        if (player !is Player) return builder.buildFuture()
        val team = player.team ?: return builder.buildFuture()

        team.allies
            .map { it.name }
            .filter { it.startsWith(builder.remaining, true) }
            .forEach { builder.suggest(it) }

        return builder.buildFuture()
    }

    fun toggle(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val team = player.team!!

        if (!team.allies.contains(targetTeam)) {
            player.sendMessage(plugin.lang.get("errors.ally_not_allied", listOf("target_team" to targetTeam.name)))
            return 1
        }

        if (!toggledPlayers.contains(player.uniqueId)) {
            toggledPlayers[player.uniqueId] = targetTeam
            player.sendMessage(plugin.lang.get("ally_chat_enabled").toComponent())
        } else {
            toggledPlayers.remove(player.uniqueId)
            player.sendMessage(plugin.lang.get("ally_chat_disabled").toComponent())
        }

        return 1
    }

    fun message(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val message = StringArgumentType.getString(ctx, "message")
        val team = player.team!!

        if (!team.allies.contains(targetTeam)) {
            player.sendMessage(plugin.lang.get("errors.ally_not_allied", listOf("target_team" to targetTeam.name)))
            return 1
        }

        team.sendAllyChatMessage(player, targetTeam, message)

        return 1
    }
}