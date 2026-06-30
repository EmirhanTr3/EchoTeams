package cat.emir.echoteams.commands.team

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.Constants
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.nameOrUniqueId
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import cat.emir.echoteams.withCommas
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
import java.util.UUID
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

    fun infoSelf(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val team = player.team!!

        player.sendMessage(buildInfoMessage(player, team))
        return 1
    }

    fun infoPlayer(ctx: CommandContext<CommandSourceStack>, target: Player): Int {
        val team = target.team

        if (team == null) {
            target.sendMessage(plugin.lang.get("errors." + TeamException.Reason.NOT_IN_TEAM.name).toComponent(
                Placeholder.unparsed("target", target.name)
            ))
            return 1
        }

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

    private fun buildPlayerList(uuids: Collection<UUID>): String {
        return uuids
            .map { plugin.server.getOfflinePlayer(it) }
            .map { it.nameOrUniqueId +
                    "<hover:show_text:'" +
                    (if (it.isOnline) "<success>Online</success>" else "<error>Offline</error>") +
                    "'>" +
                    (if (it.isOnline) " <success>●</success> " else " <error>●</error> ") +
                    "</hover>"
            }
            .joinToString(" ")
    }

    fun buildInfoMessage(player: CommandSender, team: Team): Component {
        val tagRequiredLevel = plugin.config.rootNode.node("tag", "required_level").int

        return """
            <primary>Team <secondary>${team.name}</secondary> (<secondary>${team.size}/${team.maxMembers}</secondary>) ${if (player.hasPermission(Constants.ADMIN_PERMISSION)) "(<hover:show_text:'<success>Click to copy team id.</success>'><click:copy_to_clipboard:${team.id}><secondary>${team.id}</secondary></click></hover>)" else ""}</primary>
            <primary>Owner: <secondary>${buildPlayerList(setOf(team.owner))}</secondary></primary>
            ${
                if (team.admins.isNotEmpty())
                    "<primary>Admins (${team.admins.size}): <secondary>${buildPlayerList(team.admins)}</secondary></primary>"
                else
                    "<primary>Admins (0): <secondary>None</secondary></primary>"
            }
            ${
                if (team.members.isNotEmpty())
                    "<primary>Members (${team.members.size}): <secondary>${buildPlayerList(team.members)}</secondary></primary>"
                else
                    "<primary>Members (0): <secondary>None</secondary></primary>"
            }
            <primary>Level: <secondary>${team.level}</secondary> | XP: <secondary>${team.xp.withCommas()} <primary>/</primary> ${plugin.levelManager.getXpToNextLevel(team.level).withCommas()}</secondary></primary>
            ${
                if (team.isTagUnlocked) 
                    if (team.tagEnabled)
                        "<primary>Tag: <secondary>${team.fullTag}</secondary></primary>"
                    else
                        "<primary>Tag: <hover:show_text:'<error>Tag disabled.</error>'><st><secondary>${team.fullTag}</secondary></st></hover></primary>"
                else
                    "<primary>Tag: <hover:show_text:'<error>Requires team level ${tagRequiredLevel}. (${team.level} / ${tagRequiredLevel})</error>'><error>Locked</error></hover></primary>"
            }
            <primary>Pvp: <secondary>${if (team.pvpEnabled) "<success>Enabled</success>" else "<error>Disabled</error>"}</secondary></primary>
            ${
                if (team.allies.isNotEmpty())
                    "<primary>Allies (${team.allies.size}): <secondary>${team.allies.joinToString(", ") { it.name }}</secondary></primary>"
                else
                    "<primary>Allies (0): <secondary>None</secondary></primary>"
            }
            <primary>Created At: <secondary>${DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm:ss a z").format(team.createdAt.atZone(ZoneId.of("UTC")))}</secondary></primary>
        """.trimIndent().toComponent()
    }
}