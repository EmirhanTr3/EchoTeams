package cat.emir.echoteams.commands.team.tag

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.getPlayerIfTeam
import cat.emir.echoteams.teams.TeamException
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class TagSetCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("set") {
            requires { plugin.config.rootNode.node("tag", "independent").boolean }
            argument("tag", StringArgumentType.string()) {
                executes(::execute)
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayerIfTeam() ?: return 1
        val tag = StringArgumentType.getString(ctx, "tag")
        val team = player.team!!

        if (TeamException.handle(player) {
            team.changeTag(player, tag)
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