package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.commands.team.ChatCommand
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import java.util.UUID

class AdminSocialSpyCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    companion object {
        val toggledPlayers = mutableSetOf<UUID>()
    }

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("socialspy") {
            executes(::execute)
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1

        if (!toggledPlayers.contains(player.uniqueId)) {
            toggledPlayers.add(player.uniqueId)
            player.sendMessage(plugin.lang.get("admin_social_spy_enabled").toComponent())
        } else {
            toggledPlayers.remove(player.uniqueId)
            player.sendMessage(plugin.lang.get("admin_social_spy_disabled").toComponent())
        }

        return 1
    }

}