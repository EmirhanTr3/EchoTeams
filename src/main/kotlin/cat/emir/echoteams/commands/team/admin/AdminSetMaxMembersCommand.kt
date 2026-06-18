package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AdminSetMaxMembersCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("setmaxmembers") {
            argument("team", TeamArgument()) {
                argument("maxmembers", IntegerArgumentType.integer(1)) {
                    executes(::execute)
                }
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val maxMembers = IntegerArgumentType.getInteger(ctx, "maxmembers")

        targetTeam.setMaxMembers(maxMembers)

        player.sendMessage(plugin.lang.get("admin_set_max_members_success", listOf(
            "team" to targetTeam.name,
            "max_members" to targetTeam.maxMembers.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_set_max_members_announcement", listOf(
            "max_members" to targetTeam.maxMembers.toString()
        )))

        return 1
    }
}