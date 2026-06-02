package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class InviteCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("invite") {
            argument("player", ArgumentTypes.player()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val target = ctx.getPlayer("player") ?: return 1

        val team = player.team
        if (team == null) {
            player.sendMessage(plugin.lang.get("errors.not_in_team", listOf("target" to player.name)))
            return 1
        }

        if (TeamException.handle(player, listOf("target" to target.name)) {
            team.invite(player, target)
        }.isError) return 1

        team.allMembers
            .mapNotNull { plugin.server.getPlayer(it) }
            .forEach {
                it.sendMessage(plugin.lang.get("invite_announcement", listOf(
                    "player" to player.name,
                    "target" to target.name
                )))
            }

        target.sendMessage(plugin.lang.get("invite_received")
            .replace("{team_id}", team.id)
            .toComponent(
                Placeholder.unparsed("team", team.name)
            )
        )

        return 1
    }
}