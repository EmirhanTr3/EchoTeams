package cat.emir.echoteams.commands.team.admin.tag

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class AdminTagSetCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("set") {
            argument("team", TeamArgument()) {
                argument("tag", StringArgumentType.string()) {
                    executes(::execute)
                }
            }
        }
    }

    fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val tag = StringArgumentType.getString(ctx, "tag")

        if (TeamException.handle(player) {
            targetTeam.changeTag(null, tag)
        }.isError) return 1

        targetTeam.sendMessage(plugin.lang.get("admin_tag_change_announcement").toComponent(
            Placeholder.parsed("full_tag", targetTeam.fullTag)
        ))

        player.sendMessage(plugin.lang.get("admin_tag_change_success").toComponent(
            Placeholder.parsed("full_tag", targetTeam.fullTag),
            Placeholder.unparsed("team", targetTeam.name)
        ))

        return 1
    }
}