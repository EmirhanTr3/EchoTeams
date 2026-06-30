package cat.emir.echoteams.commands.team.admin.tag

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class AdminTagToggleCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("toggle") {
            argument("team", TeamArgument()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)

        if (TeamException.handle(player) {
            targetTeam.toggleTag(null, !targetTeam.tagEnabled)
        }.isError) return 1

        targetTeam.sendMessage(plugin.lang.get(
            if (targetTeam.tagEnabled) "admin_tag_enabled_announcement" else "admin_tag_disabled_announcement"
        ).toComponent())

        player.sendMessage(plugin.lang.get(
            if (targetTeam.tagEnabled) "admin_tag_enabled_success" else "admin_tag_disabled_success",
            listOf("team" to targetTeam.name)
        ))

        return 1
    }
}