package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.teams.Team
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.entity.Player

class AdminChatCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("chat") {
            argument("team", TeamArgument()) {
                subcommand("hidden") {
                    argument("message", StringArgumentType.greedyString()) {
                        executes(::messageHidden)
                    }
                }
                argument("message", StringArgumentType.greedyString()) {
                    executes(::message)
                }
            }
        }
    }

    fun message(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return messageHidden(ctx)
        val message = StringArgumentType.getString(ctx, "message")
        val targetTeam = ctx.getArgument("team", Team::class.java)

        targetTeam.sendTeamChatMessage(player, message)

        if (!AdminSocialSpyCommand.toggledPlayers.contains(player.uniqueId)) {
            player.sendMessage(plugin.lang.get("admin_social_spy_team_chat_format").toComponent(
                Placeholder.unparsed("team", targetTeam.name),
                Placeholder.unparsed("player", player.name),
                Placeholder.component("message", PlainTextComponentSerializer.plainText().deserialize(message))
            ))
        }

        return 1
    }

    fun messageHidden(ctx: CommandContext<CommandSourceStack>): Int {
        val message = StringArgumentType.getString(ctx, "message")
        val targetTeam = ctx.getArgument("team", Team::class.java)

        targetTeam.sendTeamChatMessage(null, message)

        if (ctx.source.sender !is Player ||
            (!AdminSocialSpyCommand.toggledPlayers.contains((ctx.source.sender as Player).uniqueId))
        ) {
            ctx.source.sender.sendMessage(plugin.lang.get("admin_social_spy_team_chat_format").toComponent(
                Placeholder.unparsed("team", targetTeam.name),
                Placeholder.unparsed("player", "Server"),
                Placeholder.component("message", PlainTextComponentSerializer.plainText().deserialize(message))
            ))
        }

        return 1
    }
}