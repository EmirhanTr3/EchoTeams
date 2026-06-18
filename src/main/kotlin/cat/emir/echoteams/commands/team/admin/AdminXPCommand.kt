package cat.emir.echoteams.commands.team.admin

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.command.getPlayer
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.arguments.TeamArgument
import cat.emir.echoteams.arguments.sendMessage
import cat.emir.echoteams.teams.Team
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.LongArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class AdminXPCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("xp") {
            argument("team", TeamArgument()) {
                subcommand("set") {
                    argument("xp", LongArgumentType.longArg(0)) {
                        executes(::set)
                    }
                }
                subcommand("add") {
                    argument("xp", LongArgumentType.longArg(0)) {
                        executes(::add)
                    }
                }
                subcommand("remove") {
                    argument("xp", LongArgumentType.longArg(0)) {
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
        val xp = LongArgumentType.getLong(ctx, "xp")

        targetTeam.setXP(xp)

        player.sendMessage(plugin.lang.get("admin_xp_set_success", listOf(
            "team" to targetTeam.name,
            "xp" to targetTeam.xp.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_xp_set_announcement", listOf(
            "xp" to targetTeam.xp.toString()
        )))

        return 1
    }

    fun add(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val xp = LongArgumentType.getLong(ctx, "xp")

        targetTeam.setXP(targetTeam.xp + xp)

        player.sendMessage(plugin.lang.get("admin_xp_add_success", listOf(
            "team" to targetTeam.name,
            "xp" to xp.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_xp_set_announcement", listOf(
            "xp" to targetTeam.xp.toString()
        )))

        return 1
    }

    fun remove(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)
        val xp = LongArgumentType.getLong(ctx, "xp")

        if (targetTeam.xp - xp < 0) {
            player.sendMessage(plugin.lang.get("errors.admin_xp_min", listOf(
                "min_xp" to 0.toString()
            )))
            return 1
        }

        targetTeam.setXP(targetTeam.xp - xp)

        player.sendMessage(plugin.lang.get("admin_xp_remove_success", listOf(
            "team" to targetTeam.name,
            "xp" to xp.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_xp_set_announcement", listOf(
            "xp" to targetTeam.xp.toString()
        )))

        return 1
    }

    fun reset(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.getPlayer() ?: return 1
        val targetTeam = ctx.getArgument("team", Team::class.java)

        targetTeam.setXP(0)

        player.sendMessage(plugin.lang.get("admin_xp_set_success", listOf(
            "team" to targetTeam.name,
            "xp" to targetTeam.xp.toString()
        )))

        targetTeam.sendMessage(plugin.lang.get("admin_xp_set_announcement", listOf(
            "xp" to targetTeam.xp.toString()
        )))

        return 1
    }
}