package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.ArgumentTeamMemberArgument
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.arguments.getOfflinePlayer
import cat.emir.echoteams.arguments.nameOrUniqueId
import cat.emir.echoteams.arguments.sendMessage
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AdminKickCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("kick") {
            argument("team", TeamArgument()) {
                argument("player", ArgumentTeamMemberArgument()) {
                    executes(::execute)
                }
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val targetPlayer = ctx.getOfflinePlayer("player") ?: return 1

        if (TeamException.handle(player, listOf("target" to targetPlayer.nameOrUniqueId)) {
            targetTeam.kick(null, targetPlayer)
        }.isError) return 1

        targetTeam.sendMessage(plugin.lang.get("admin_kick_announcement", listOf(
            "target" to targetPlayer.nameOrUniqueId
        )))

        targetPlayer.sendMessage(plugin.lang.get("kick_received", listOf("team" to targetTeam.name)))

        player.sendMessage(plugin.lang.get("admin_kick_success", listOf(
            "target" to targetPlayer.nameOrUniqueId,
            "team" to targetTeam.name
        )))

        return 1
    }
}