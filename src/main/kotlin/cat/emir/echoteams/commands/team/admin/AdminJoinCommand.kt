package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.OfflinePlayerArgument
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.arguments.getOfflinePlayer
import cat.emir.echoteams.arguments.nameOrUniqueId
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AdminJoinCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("join") {
            argument("team", TeamArgument()) {
                executes(::self)
                argument("player", OfflinePlayerArgument()) {
                    executes(::other)
                }
            }
        }
    }

    fun self(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)

        if (TeamException.handle(player, listOf("target" to player.name)) {
            targetTeam.forceJoin(player)
        }.isError) return 1

        targetTeam.sendMessage(plugin.lang.get("invite_accepted_announcement", listOf(
            "player" to player.name
        )))

        player.sendMessage(plugin.lang.get("admin_join_success_self", listOf(
            "team" to targetTeam.name
        )))

        return 1
    }

    fun other(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val targetPlayer = ctx.getOfflinePlayer("player") ?: return 1

        if (TeamException.handle(player, listOf("target" to targetPlayer.nameOrUniqueId)) {
            targetTeam.forceJoin(targetPlayer)
        }.isError) return 1

        targetTeam.sendMessage(plugin.lang.get("invite_accepted_announcement", listOf(
            "player" to targetPlayer.nameOrUniqueId
        )))

        player.sendMessage(plugin.lang.get("admin_join_success_other", listOf(
            "target" to targetPlayer.nameOrUniqueId,
            "team" to targetTeam.name
        )))

        return 1
    }
}