package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.api.events.PlayerPreTeamCreateEvent
import cat.emir.echoteams.api.events.PlayerTeamCreateEvent
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class CreateCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("create") {
            requires { it.sender.hasPermission("echoteams.create") }
            argument("name", StringArgumentType.string()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val name = StringArgumentType.getString(ctx, "name")

        val preEvent = PlayerPreTeamCreateEvent(player, name)
        plugin.server.pluginManager.callEvent(preEvent)
        if (preEvent.isCancelled) return 1

        val team = TeamException.handle(player, listOf(
            "target" to player.name,
            "min" to plugin.config.rootNode.node("name", "min_length").int.toString(),
            "max" to plugin.config.rootNode.node("name", "max_length").int.toString()
        )) {
            plugin.teamManager.new(name, player)
        }.data ?: return 1

        val event = PlayerTeamCreateEvent(player, team)
        plugin.server.pluginManager.callEvent(event)

        player.sendMessage(plugin.lang.get("create_success", listOf("name" to team.name)))

        return 1
    }
}