package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

class InfoCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("info") {
            executes(::infoSelf)
        }
    }

    fun infoSelf(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val team = player.team

        if (team == null) {
            player.sendMessage(plugin.lang.get(TeamException.Reason.NOT_IN_TEAM.name).toComponent(
                Placeholder.unparsed("target", player.name)
            ))
            return 1
        }

        player.sendMessage("""
            <primary>Team <secondary>${team.name}</secondary> (<secondary>${team.size}/${team.maxMembers}</secondary>) ${if (player.hasPermission("echoteams.admin")) "(<secondary>${team.id}</secondary>)" else ""}</primary>
            <primary>Owner: <secondary>${plugin.server.getOfflinePlayer(team.owner).name}</secondary></primary>
            ${
                if (team.admins.isNotEmpty())
                    "<primary>Admins: <secondary>${team.admins.joinToString(", ") { plugin.server.getOfflinePlayer(it).name.toString() }}</secondary></primary>"
                else
                    "<primary>Admins: <secondary>None</secondary></primary>"
            }
            ${
                if (team.members.isNotEmpty())
                    "<primary>Members: <secondary>${team.members.joinToString(", ") { plugin.server.getOfflinePlayer(it).name.toString() }}</secondary></primary>"
                else
                    "<primary>Members: <secondary>None</secondary></primary>"
            }
            <primary>Coins: <secondary>${team.coins.roundToLong()}</secondary></primary>
            ${
                if (team.isTagUnlocked) 
                    "<primary>Tag: <secondary><#${team.tagColor.asHexString()}>${team.tagStyle.start}${team.tag}${team.tagStyle.end}</#${team.tagColor.asHexString()}></secondary></primary>"
                else
                    "<primary>Tag: <error>Locked</error></primary>"
            }
            <primary>Pvp: <secondary>${if (team.pvpEnabled) "<success>Yes</success>" else "<error>No</error>"}</secondary></primary>
            ${
                if (team.allies.isNotEmpty())
                    "<primary>Allies: <secondary>${team.allies.joinToString(", ") { it.name }}</secondary></primary>"
                else
                    "<primary>Allies: <secondary>None</secondary></primary>"
            }
            <primary>Created At <secondary>${DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss").format(team.createdAt.atZone(ZoneOffset.UTC))}</secondary></primary>
        """.trimIndent().toComponent())

        return 1
    }
}