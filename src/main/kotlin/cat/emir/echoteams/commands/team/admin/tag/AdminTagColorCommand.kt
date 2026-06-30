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
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

class AdminTagColorCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("color") {
            argument("team", TeamArgument()) {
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
                        executes(::custom)
                    }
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

    fun preset(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val color = Team.TagColorPresets.values()
            .find { it.first == StringArgumentType.getString(ctx, "color1").uppercase() }
            ?.second

        if (color == null) {
            player.sendMessage("<error>Unknown tag color</error>".toComponent())
            return 1
        }

        if (TeamException.handle(player) {
            targetTeam.changeTagColor(null, color)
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

    fun custom(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val color1 = TextColor.fromHexString("#" + StringArgumentType.getString(ctx, "color1"))
        val color2 = TextColor.fromHexString("#" + StringArgumentType.getString(ctx, "color2"))

        if (color1 == null || color2 == null) {
            player.sendMessage("<error>Invalid tag color</error>".toComponent())
            return 1
        }

        val color = Team.TagColor(color1, color2)

        if (TeamException.handle(player) {
            targetTeam.changeTagColor(null, color)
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