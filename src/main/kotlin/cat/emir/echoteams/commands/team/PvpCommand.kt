package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class PvpCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("pvp") {
            executes(::execute)
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val team = player.team!!

        if (TeamException.handle(player) {
            team.togglePvp(player, !team.pvpEnabled)
        }.isError) return 1

        team.allMembers
            .mapNotNull { plugin.server.getPlayer(it) }
            .forEach {
                it.sendMessage(plugin.lang.get(
                    if (team.pvpEnabled) "pvp_enabled_announcement" else "pvp_disabled_announcement",
                    listOf("player" to player.name)
                ))
            }

        return 1
    }
}