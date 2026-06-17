package cat.emir.echoteams.commands.team.tag

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.entity.Player

class TagColorCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("color") {
            argument("color1", StringArgumentType.word()) {
                executes(::preset)
                suggests { _, builder ->
                    Team.TagColorPresets.values()
                        .map { it.first.lowercase() }
                        .filter { it.startsWith(builder.remaining, true) }
                        .forEach { builder.suggest(it) }

                    builder.buildFuture()
                }
                argument("color2", StringArgumentType.word()) {
                    requires {
                        val player = it.sender
                        if (player !is Player) return@requires false
                        val team = player.team ?: return@requires false

                        val reqLevel = plugin.config.rootNode.node("tag", "color", "custom", "required_level").int
                        val reqPermission = plugin.config.rootNode.node("tag", "color", "custom", "require_permission").boolean

                        if (team.level > reqLevel) {
                            if (reqPermission) {
                                return@requires player.hasPermission("echoteams.tag.color.custom")
                            }
                            return@requires true
                        }

                        false
                    }
                    executes(::custom)
                }
            }
        }
    }

    fun preset(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val color = Team.TagColorPresets.values()
            .find { it.first == StringArgumentType.getString(ctx, "color1").uppercase() }
            ?.second
        val team = player.team!!

        if (color == null) {
            player.sendMessage("<error>Unknown tag color</error>".toComponent())
            return 1
        }

        if (TeamException.handle(player) {
            team.changeTagColor(player, color)
        }.isError) return 1

        team.allOnlineMembers.forEach {
            it.sendMessage(plugin.lang.get("tag_change_announcement").toComponent(
                Placeholder.parsed("full_tag", team.fullTag),
                Placeholder.unparsed("player", player.name)
            ))
        }

        return 1
    }

    fun custom(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val color1 = TextColor.fromHexString("#" + StringArgumentType.getString(ctx, "color1"))
        val color2 = TextColor.fromHexString("#" + StringArgumentType.getString(ctx, "color2"))
        val team = player.team!!

        if (color1 == null || color2 == null) {
            player.sendMessage("<error>Invalid tag color</error>".toComponent())
            return 1
        }

        val color = Team.TagColor(color1, color2)

        if (TeamException.handle(player) {
            team.changeTagColor(player, color)
        }.isError) return 1

        team.allOnlineMembers.forEach {
            it.sendMessage(plugin.lang.get("tag_change_announcement").toComponent(
                Placeholder.parsed("full_tag", team.fullTag),
                Placeholder.unparsed("player", player.name)
            ))
        }

        return 1
    }
}