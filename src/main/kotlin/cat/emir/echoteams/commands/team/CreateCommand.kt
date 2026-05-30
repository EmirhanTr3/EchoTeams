package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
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

        val team = TeamException.handle(player, listOf(
            "target" to player.name,
            "min" to plugin.config.rootNode.node("name", "min_length").int.toString(),
            "max" to plugin.config.rootNode.node("name", "max_length").int.toString()
        )) {
            plugin.teamManager.new(name, player)
        } ?: return 1

        player.sendMessage("<primary>You have created team <secondary>${team.name}</secondary>!</primary>".toComponent())

        return 1
    }
}