package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.arguments.sendMessage
import cat.emir.echoteams.teams.Team
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AdminLevelCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("level") {
            argument("team", TeamArgument()) {
                subcommand("set") {
                    argument("level", IntegerArgumentType.integer(1, plugin.levelManager.MAX_LEVEL)) {
                        executes(::set)
                    }
                }
                subcommand("add") {
                    argument("level", IntegerArgumentType.integer(1, plugin.levelManager.MAX_LEVEL)) {
                        executes(::add)
                    }
                }
                subcommand("remove") {
                    argument("level", IntegerArgumentType.integer(1, plugin.levelManager.MAX_LEVEL)) {
                        executes(::remove)
                    }
                }
                subcommand("reset") {
                    executes(::reset)
                }
            }
        }
    }

    fun set(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val level = IntegerArgumentType.getInteger(ctx, "level")

        targetTeam.setLevel(level)

        player.sendMessage(plugin.lang.get("admin_level_set_success", listOf(
            "team" to targetTeam.name,
            "level" to targetTeam.level.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_level_set_announcement", listOf(
            "level" to targetTeam.level.toString()
        )))

        return 1
    }

    fun add(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val level = IntegerArgumentType.getInteger(ctx, "level")

        if (targetTeam.level + level > plugin.levelManager.MAX_LEVEL) {
            player.sendMessage(plugin.lang.get("errors.admin_level_max", listOf(
                "max_level" to plugin.levelManager.MAX_LEVEL.toString()
            )))
            return 1
        }

        targetTeam.setLevel(targetTeam.level + level)

        player.sendMessage(plugin.lang.get("admin_level_add_success", listOf(
            "team" to targetTeam.name,
            "level" to level.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_level_set_announcement", listOf(
            "level" to targetTeam.level.toString()
        )))

        return 1
    }

    fun remove(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val level = IntegerArgumentType.getInteger(ctx, "level")

        if (targetTeam.level - level < 1) {
            player.sendMessage(plugin.lang.get("errors.admin_level_min", listOf(
                "min_level" to 1.toString()
            )))
            return 1
        }

        targetTeam.setLevel(targetTeam.level - level)

        player.sendMessage(plugin.lang.get("admin_level_remove_success", listOf(
            "team" to targetTeam.name,
            "level" to level.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_level_set_announcement", listOf(
            "level" to targetTeam.level.toString()
        )))

        return 1
    }

    fun reset(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)

        targetTeam.setLevel(1)
        targetTeam.setXP(0)

        player.sendMessage(plugin.lang.get("admin_level_set_success", listOf(
            "team" to targetTeam.name,
            "level" to targetTeam.level.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_level_set_announcement", listOf(
            "level" to targetTeam.level.toString()
        )))

        return 1
    }
}