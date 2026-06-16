package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import java.util.UUID

class ChatCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    companion object {
        val toggledPlayers = mutableSetOf<UUID>()
    }

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("chat") {
            executes(::toggle)
            argument("message", StringArgumentType.greedyString()) {
                executes(::message)
            }
        }
    }

    fun toggle(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1

        if (!toggledPlayers.contains(player.uniqueId)) {
            toggledPlayers.add(player.uniqueId)
            player.sendMessage(plugin.lang.get("team_chat_enabled").toComponent())
        } else {
            toggledPlayers.remove(player.uniqueId)
            player.sendMessage(plugin.lang.get("team_chat_disabled").toComponent())
        }

        return 1
    }

    fun message(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val message = StringArgumentType.getString(ctx, "message")
        val team = player.team!!

        team.sendTeamChatMessage(player, message)

        return 1
    }
}