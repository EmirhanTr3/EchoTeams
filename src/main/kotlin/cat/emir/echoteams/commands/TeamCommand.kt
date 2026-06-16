package cat.emir.echoteams.commands

import cat.emir.echolib.command.PluginCommand
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.commands.team.ChatCommand
import cat.emir.echoteams.commands.team.CreateCommand
import cat.emir.echoteams.commands.team.DemoteCommand
import cat.emir.echoteams.commands.team.InfoCommand
import cat.emir.echoteams.commands.team.InviteAcceptCommand
import cat.emir.echoteams.commands.team.InviteCommand
import cat.emir.echoteams.commands.team.InviteDeclineCommand
import cat.emir.echoteams.commands.team.KickCommand
import cat.emir.echoteams.commands.team.LeaveCommand
import cat.emir.echoteams.commands.team.PromoteCommand
import cat.emir.echoteams.commands.team.PvpCommand
import cat.emir.echoteams.commands.team.ReloadCommand
import cat.emir.echoteams.commands.team.RenameCommand
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack

class TeamCommand(plugin: EchoTeams) : PluginCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("team") {
            subcommand(CreateCommand(plugin).getCommand())
            subcommand(InfoCommand(plugin).getCommand())
            subcommand(RenameCommand(plugin).getCommand())
            subcommand(InviteCommand(plugin).getCommand())
            subcommand(InviteAcceptCommand(plugin).getCommand())
            subcommand(InviteDeclineCommand(plugin).getCommand())
            subcommand(LeaveCommand(plugin).getCommand())
            subcommand(KickCommand(plugin).getCommand())
            subcommand(PromoteCommand(plugin).getCommand())
            subcommand(DemoteCommand(plugin).getCommand())
            subcommand(PvpCommand(plugin).getCommand())
            subcommand(ChatCommand(plugin).getCommand())

            subcommand(ReloadCommand(plugin).getCommand())
            subcommand(TestCommand(plugin).getCommand())
        }
    }

}