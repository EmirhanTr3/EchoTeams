package cat.emir.echoteams.arguments

import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.teams.Team
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import io.papermc.paper.command.brigadier.MessageComponentSerializer
import io.papermc.paper.command.brigadier.argument.CustomArgumentType
import java.util.concurrent.CompletableFuture

class TeamArgument : CustomArgumentType.Converted<Team, String> {
    val plugin = EchoTeams.instance

    val ERROR_TEAM_NOT_FOUND: DynamicCommandExceptionType = DynamicCommandExceptionType { name: Any? ->
        MessageComponentSerializer.message().serialize(
            plugin.lang.get("errors.team_not_found_name", listOf("team" to name.toString()))
        )
    }

    override fun convert(nativeType: String): Team {
        val team = if (nativeType.startsWith("id:", true)) {
            plugin.teamManager.fromId(nativeType.substring("id:".length))
        } else {
            plugin.teamManager.fromName(nativeType).firstOrNull()
        }

        if (team == null) throw ERROR_TEAM_NOT_FOUND.create(nativeType)

        return team
    }

    override fun getNativeType(): ArgumentType<String> {
        return StringArgumentType.string()
    }

    override fun <S : Any> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        plugin.teamDatabase.teams.values
            .map { it.name }
            .filter { it.startsWith(builder.remaining, true) }
            .forEach { builder.suggest(it) }

        return builder.buildFuture()
    }
}