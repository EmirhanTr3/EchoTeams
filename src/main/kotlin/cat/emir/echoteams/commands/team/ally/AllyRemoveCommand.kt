package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AllyRemoveCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("remove") {
            argument("team", TeamArgument()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java) ?: return 1
        val team = player.team!!

        if (TeamException.handle(player, listOf("target_team" to targetTeam.name)) {
            team.unally(player, targetTeam)
        }.isError) return 1

        team.allOnlineMembers.forEach {
            it.sendMessage(plugin.lang.get("unally_announcement", listOf("target_team" to targetTeam.name)))
        }

        targetTeam.allOnlineMembers.forEach {
            it.sendMessage(plugin.lang.get("unally_announcement", listOf("target_team" to team.name)))
        }

        return 1
    }
}