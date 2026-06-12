package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.argument.ArgumentTypes

class KickCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("kick") {
            argument("player", ArgumentTypes.player()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val target = ctx.getPlayer("player") ?: return 1
        val team = player.team!!

        if (TeamException.handle(player, listOf("target" to target.name)) {
            team.kick(player, target)
        }.isError) return 1

        team.allMembers
            .mapNotNull { plugin.server.getPlayer(it) }
            .forEach {
                it.sendMessage(plugin.lang.get("kick_announcement", listOf(
                    "player" to player.name,
                    "target" to target.name
                )))
            }

        target.sendMessage(plugin.lang.get("kick_received", listOf("team" to team.name)))

        return 1
    }
}