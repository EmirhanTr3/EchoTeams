package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class AllyAddCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("add") {
            argument("team", TeamArgument()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java) ?: return 1
        val team = player.team!!

        val result = TeamException.handle(player, listOf("target_team" to targetTeam.name)) {
            team.ally(player, targetTeam)
        }.data ?: return 1

        // sent request
        if (result == 0.toByte()) {
            team.allOnlineMembers.forEach {
                it.sendMessage(plugin.lang.get("ally_announcement", listOf(
                    "player" to player.name,
                    "target_team" to targetTeam.name
                )))
            }

            val owner = plugin.server.getPlayer(targetTeam.owner)
            owner?.sendMessage(plugin.lang.get("ally_received")
                .replace("{target_team_id}", team.id)
                .toComponent(
                    Placeholder.unparsed("target_team", team.name)
                )
            )

        // accepted request
        } else {
            team.allOnlineMembers.forEach {
                it.sendMessage(plugin.lang.get("ally_accepted_announcement", listOf("target_team" to targetTeam.name)))
            }

            targetTeam.allOnlineMembers.forEach {
                it.sendMessage(plugin.lang.get("ally_accepted_announcement", listOf("target_team" to team.name)))
            }
        }

        return 1
    }
}