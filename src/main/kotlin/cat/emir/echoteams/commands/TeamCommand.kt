package cat.emir.echoteams.commands

import cat.emir.echolib.command.PluginCommand
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.commands.team.CreateCommand
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack

class TeamCommand(plugin: EchoTeams) : PluginCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("team") {
            subcommand(CreateCommand(plugin).getCommand())
        }
    }

}