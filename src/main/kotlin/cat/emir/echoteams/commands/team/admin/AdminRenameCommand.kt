package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.arguments.sendMessage
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AdminRenameCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("rename") {
            argument("team", TeamArgument()) {
                argument("name", StringArgumentType.string()) {
                    executes(::execute)
                }
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val name = StringArgumentType.getString(ctx, "name")
        val oldName = targetTeam.name

        if (TeamException.handle(player) {
            targetTeam.rename(null, name)
        }.isError) return 1

        player.sendMessage(plugin.lang.get("admin_rename_success", listOf(
            "old_name" to oldName,
            "new_name" to targetTeam.name
        )))

        targetTeam.sendMessage(plugin.lang.get("rename_announcement", listOf("name" to targetTeam.name)))

        return 1
    }
}