package cat.emir.echoteams.arguments

import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.MessageComponentSerializer
import io.papermc.paper.command.brigadier.argument.CustomArgumentType
import net.kyori.adventure.text.Component
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.util.concurrent.CompletableFuture
import kotlin.text.startsWith

fun CommandContext<CommandSourceStack>.getOfflinePlayer(argument: String): OfflinePlayer? {
    return this.getArgument(argument, OfflinePlayer::class.java)
}

val OfflinePlayer.nameOrUniqueId: String
    get() = this.name ?: this.uniqueId.toString()

fun OfflinePlayer.sendMessage(message: Component) {
    if (this.isOnline) {
        (this as Player).sendMessage(message)
    }
}

open class OfflinePlayerArgument : CustomArgumentType.Converted<OfflinePlayer, String> {
    val plugin = EchoTeams.instance

    val ERROR_PLAYER_NOT_FOUND: DynamicCommandExceptionType = DynamicCommandExceptionType { name: Any? ->
        MessageComponentSerializer.message().serialize("<red>No player was found</red>".toComponent())
    }

    override fun convert(nativeType: String): OfflinePlayer {
        return plugin.server.getOfflinePlayerIfCached(nativeType) ?: throw ERROR_PLAYER_NOT_FOUND.create(nativeType)
    }

    override fun getNativeType(): ArgumentType<String> {
        return StringArgumentType.word()
    }

    override fun <S : Any> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        plugin.server.offlinePlayers
            .filter { it.nameOrUniqueId.startsWith(builder.remaining, true) }
            .forEach { builder.suggest(it.nameOrUniqueId) }

        return builder.buildFuture()
    }
}