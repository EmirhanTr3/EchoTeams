package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.arguments.sendMessage
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class AdminInviteCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("invite") {
            argument("team", TeamArgument()) {
                argument("player", ArgumentTypes.player()) {
                    executes(::execute)
                }
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val targetPlayer = ctx.getPlayer("player") ?: return 1

        if (TeamException.handle(player, listOf("target" to targetPlayer.name)) {
            targetTeam.invite(null, targetPlayer)
        }.isError) return 1

        targetTeam.sendMessage(plugin.lang.get("admin_invite_announcement", listOf("target" to targetPlayer.name)))

        targetPlayer.sendMessage(plugin.lang.get("invite_received")
            .replace("{team_id}", targetTeam.id)
            .toComponent(
                Placeholder.unparsed("team", targetTeam.name)
            )
        )

        player.sendMessage(plugin.lang.get("admin_invite_success", listOf(
            "target" to targetPlayer.name,
            "team" to targetTeam.name
        )))

        return 1
    }
}