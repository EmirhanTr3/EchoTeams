package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamMemberArgument
import cat.emir.echoteams.arguments.getOfflinePlayer
import cat.emir.echoteams.arguments.nameOrUniqueId
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class PromoteCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("promote") {
            argument("player", TeamMemberArgument()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val target = ctx.getOfflinePlayer("player") ?: return 1
        val team = player.team!!

        if (TeamException.handle(player, listOf("target" to target.nameOrUniqueId)) {
            team.promote(player, target)
        }.isError) return 1

        team.allOnlineMembers.forEach {
            it.sendMessage(plugin.lang.get("promote_announcement", listOf(
                "player" to player.name,
                "target" to target.nameOrUniqueId
            )))
        }

        return 1
    }
}