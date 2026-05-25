package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class CreateCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("create") {
            requires { it.sender.hasPermission("echoteams.create") }
            executes(::execute)
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        ctx.source.sender.sendMessage("works".toComponent())
        return 1
    }
}