package cat.emir.echoteams.commands

import cat.emir.echolib.command.PluginCommand
import cat.emir.echoteams.Constants
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.commands.team.*
import cat.emir.echoteams.commands.team.admin.*
import cat.emir.echoteams.commands.team.admin.tag.*
import cat.emir.echoteams.commands.team.ally.*
import cat.emir.echoteams.commands.team.tag.*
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
            subcommand(DisbandCommand(plugin).getCommand())
            subcommand(TransferCommand(plugin).getCommand())

            subcommand("ally") {
                subcommand(AllyAddCommand(plugin).getCommand())
                subcommand(AllyRemoveCommand(plugin).getCommand())
                subcommand(AllyChatCommand(plugin).getCommand())
            }

            subcommand("tag") {
                subcommand(TagToggleCommand(plugin).getCommand())
                subcommand(TagSetCommand(plugin).getCommand())
                subcommand(TagStyleCommand(plugin).getCommand())
                subcommand(TagColorCommand(plugin).getCommand())
            }

            subcommand("admin") {
                requires { it.sender.hasPermission(Constants.ADMIN_PERMISSION) }
                subcommand(AdminSetMaxMembersCommand(plugin).getCommand())
                subcommand(AdminLevelCommand(plugin).getCommand())
                subcommand(AdminXPCommand(plugin).getCommand())
                subcommand(AdminRenameCommand(plugin).getCommand())
                subcommand(AdminInviteCommand(plugin).getCommand())
                subcommand(AdminKickCommand(plugin).getCommand())
                subcommand(AdminPromoteCommand(plugin).getCommand())
                subcommand(AdminDemoteCommand(plugin).getCommand())
                subcommand(AdminPvpCommand(plugin).getCommand())
                subcommand(AdminJoinCommand(plugin).getCommand())
                subcommand(AdminChatCommand(plugin).getCommand())
                subcommand(AdminSocialSpyCommand(plugin).getCommand())
                subcommand(AdminDisbandCommand(plugin).getCommand())
                subcommand(AdminTransferCommand(plugin).getCommand())

                subcommand("tag") {
                    subcommand(AdminTagToggleCommand(plugin).getCommand())
                    subcommand(AdminTagSetCommand(plugin).getCommand())
                    subcommand(AdminTagStyleCommand(plugin).getCommand())
                    subcommand(AdminTagColorCommand(plugin).getCommand())
                }
            }

            subcommand(ReloadCommand(plugin).getCommand())
            subcommand(TestCommand(plugin).getCommand())
        }
    }

}