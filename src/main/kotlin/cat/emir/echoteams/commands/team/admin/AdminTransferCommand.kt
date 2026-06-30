package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.ArgumentTeamMemberArgument
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.arguments.getOfflinePlayer
import cat.emir.echoteams.arguments.nameOrUniqueId
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AdminTransferCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("transfer") {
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

        TeamException.handle(player, listOf("target" to targetPlayer.nameOrUniqueId)) {
            targetTeam.adminTransferOwnership(player, targetPlayer)
        }

        return 1
    }
}