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

class RenameCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("rename") {
            argument("name", StringArgumentType.string()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val name = StringArgumentType.getString(ctx, "name")

        val team = player.team
        if (team == null) {
            player.sendMessage(plugin.lang.get("errors.not_in_team", listOf("target" to player.name)))
            return 1
        }

        if (TeamException.handle(player, listOf(
            "target" to player.name,
            "min" to plugin.config.rootNode.node("name", "min_length").int.toString(),
            "max" to plugin.config.rootNode.node("name", "max_length").int.toString()
        )) {
            team.rename(player, name)
        }.isError) return 1

        player.sendMessage(plugin.lang.get("rename_success", listOf("name" to team.name)))

        return 1
    }
}