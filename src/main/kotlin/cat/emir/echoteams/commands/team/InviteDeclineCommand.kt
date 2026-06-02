package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class InviteDeclineCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("decline") {
            argument("team", TeamArgument()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val team = ctx.getArgument("team", Team::class.java)

        if (TeamException.handle(player, listOf("target" to player.name)) {
            team.declineInvite(player)
        }.isError) return 1

        team.allMembers
            .mapNotNull { plugin.server.getPlayer(it) }
            .forEach {
                it.sendMessage(plugin.lang.get("invite_declined_announcement", listOf("player" to player.name)))
            }

        player.sendMessage(plugin.lang.get("invite_declined", listOf("team" to team.name)))

        return 1
    }
}