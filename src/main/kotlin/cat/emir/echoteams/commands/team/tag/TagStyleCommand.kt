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
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class TagStyleCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("style") {
            argument("style", StringArgumentType.word()) {
                executes(::execute)
                suggests { _, builder ->
                    Team.TagStyle.values()
                        .map { it.key.lowercase() }
                        .filter { it.startsWith(builder.remaining, true) }
                        .forEach { builder.suggest(it) }

                    builder.buildFuture()
                }
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val style = Team.TagStyle.fromKey(StringArgumentType.getString(ctx, "style").uppercase())
        val team = player.team!!

        if (style == null) {
            player.sendMessage("<error>Unknown tag style</error>".toComponent())
            return 1
        }

        if (TeamException.handle(player) {
            team.changeTagStyle(player, style)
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