package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.text.DecimalFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

class InfoCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("info") {
            executes(::infoSelf)
            argument("team", StringArgumentType.string()) {
                executes { ctx ->
                    val input = StringArgumentType.getString(ctx, "team")

                    val player = plugin.server.getPlayerExact(input)
                    if (player != null) {
                        infoPlayer(ctx, player)
                    } else {
                        infoTeamName(ctx, input)
                    }
                }
                suggests { _, builder ->
                    (plugin.teamDatabase.teams.values
                        .map { it.name } + (plugin.server.onlinePlayers.map { it.name }))
                        .filter { it.startsWith(builder.remaining, true) }
                        .forEach { builder.suggest(it) }

                    builder.buildFuture()
                }
            }
        }
    }

    private fun getTeam(player: Player): Team? {
        val team = player.team

        if (team == null) {
            player.sendMessage(plugin.lang.get(TeamException.Reason.NOT_IN_TEAM.name).toComponent(
                Placeholder.unparsed("target", player.name)
            ))
            return null
        }

        return team
    }

    fun infoSelf(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val team = getTeam(player) ?: return 1

        player.sendMessage(buildInfoMessage(player, team))
        return 1
    }

    fun infoPlayer(ctx: CommandContext<CommandSourceStack>, target: Player): Int {
        val team = getTeam(target) ?: return 1

        ctx.source.sender.sendMessage(buildInfoMessage(ctx.source.sender, team))
        return 1
    }

    fun infoTeamName(ctx: CommandContext<CommandSourceStack>, nameInput: String): Int {
        val team = plugin.teamManager.fromName(nameInput)

        if (team.isEmpty()) {
            ctx.source.sender.sendMessage(plugin.lang.get("errors.team_not_found_name", listOf("team" to nameInput)))
            return 1
        }

        ctx.source.sender.sendMessage(buildInfoMessage(ctx.source.sender, team.first()))
        return 1
    }

    fun buildInfoMessage(player: CommandSender, team: Team): Component {
        return """
            <primary>Team <secondary>${team.name}</secondary> (<secondary>${team.size}/${team.maxMembers}</secondary>) ${if (player.hasPermission("echoteams.admin")) "(<hover:show_text:'<success>Click to copy team id.</success>'><click:copy_to_clipboard:${team.id}><secondary>${team.id}</secondary></click></hover>)" else ""}</primary>
            <primary>Owner: <secondary>${plugin.server.getOfflinePlayer(team.owner).name}</secondary></primary>
            ${
                if (team.admins.isNotEmpty())
                    "<primary>Admins (${team.admins.size}): <secondary>${team.admins.joinToString(", ") { plugin.server.getOfflinePlayer(it).name.toString() }}</secondary></primary>"
                else
                    "<primary>Admins (0): <secondary>None</secondary></primary>"
            }
            ${
                if (team.members.isNotEmpty())
                    "<primary>Members ${team.members.size}: <secondary>${team.members.joinToString(", ") { plugin.server.getOfflinePlayer(it).name.toString() }}</secondary></primary>"
                else
                    "<primary>Members (0): <secondary>None</secondary></primary>"
            }
            <primary>Coins: <secondary>${DecimalFormat("#,###").format(team.coins.roundToLong())}</secondary></primary>
            ${
                if (team.isTagUnlocked) 
                    "<primary>Tag: <secondary><${team.tagColor.asHexString()}>${team.tagStyle.start}${team.tag}${team.tagStyle.end}</${team.tagColor.asHexString()}></secondary></primary>"
                else
                    "<primary>Tag: <error>Locked</error></primary>"
            }
            <primary>Pvp: <secondary>${if (team.pvpEnabled) "<success>Enabled</success>" else "<error>Disabled</error>"}</secondary></primary>
            ${
                if (team.allies.isNotEmpty())
                    "<primary>Allies ${team.allies.size}: <secondary>${team.allies.joinToString(", ") { it.name }}</secondary></primary>"
                else
                    "<primary>Allies (0): <secondary>None</secondary></primary>"
            }
            <primary>Created At: <secondary>${DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm:ss a z").format(team.createdAt.atZone(ZoneId.of("UTC")))}</secondary></primary>
        """.trimIndent().toComponent()
    }
}