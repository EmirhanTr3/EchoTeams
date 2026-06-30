package cat.emir.echoteams.commands

import cat.emir.echolib.command.PluginSubCommand
import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.Constants
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.teams.TeamException
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

class TestCommand(plugin: EchoTeams) : PluginSubCommand<EchoTeams>(plugin) {

    override fun getCommand(): LiteralArgumentBuilder<CommandSourceStack> {
        return command("test") {
            requires { it.sender.hasPermission(Constants.ADMIN_PERMISSION) }
            subcommand("lang") {
                subcommand("error") {
                    subcommand("all") {
                        executes(::testLangErrorAll)
                    }
                    argument("key", StringArgumentType.word()) {
                        executes(::testLangErrorKey)
                        suggests { _, builder ->
                            TeamException.Reason.entries
                                .map { it.name }
                                .filter { it.startsWith(builder.remaining, true) }
                                .forEach { builder.suggest(it) }

                            builder.buildFuture()
                        }
                    }
                }
                subcommand("all") {
                    executes(::testLangAll)
                }
                argument("key", StringArgumentType.word()) {
                    executes(::testLangKey)
                    suggests { _, builder ->
                        plugin.lang.all.forEach {
                            builder.suggest(it.key)
                        }

                        builder.buildFuture()
                    }
                }
            }
        }
    }

    fun testLangAll(ctx: CommandContext<CommandSourceStack>): Int {
        plugin.lang.all.forEach {
            ctx.source.sender.sendMessage("<success>${it.key}:</success> ${it.value}".toComponent())
        }

        return 1
    }

    fun testLangKey(ctx: CommandContext<CommandSourceStack>): Int {
        val key = StringArgumentType.getString(ctx, "key")

        if (plugin.lang.all[key] == null) {
            ctx.source.sender.sendMessage("<error>Invalid key.</error>".toComponent())
            return 1
        }

        ctx.source.sender.sendMessage("<success>$key:</success> ${plugin.lang.all[key]}".toComponent())

        return 1
    }

    fun testLangErrorAll(ctx: CommandContext<CommandSourceStack>): Int {
        plugin.lang.load()

        TeamException.Reason.entries.forEach {
            val message = plugin.lang.getOrNull("errors.${it.name.lowercase()}") ?: "missing message"

            ctx.source.sender.sendMessage("<success>${it.name}:</success> $message".toComponent())
        }

        return 1
    }

    fun testLangErrorKey(ctx: CommandContext<CommandSourceStack>): Int {
        plugin.lang.load()

        val key = try {
            TeamException.Reason.valueOf(StringArgumentType.getString(ctx, "key"))
        } catch (_: IllegalArgumentException) {
            ctx.source.sender.sendMessage("<error>Invalid key.</error>".toComponent())
            return 1
        }.name

        val message = plugin.lang.getOrNull("errors.${key.lowercase()}") ?: "missing message"

        ctx.source.sender.sendMessage("<success>${key}:</success> $message".toComponent())
        return 1
    }
}