package cat.emir.echoteams.arguments

import cat.emir.echoteams.teams.Team
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.concurrent.CompletableFuture
import kotlin.text.startsWith

/**
 * requires a [TeamArgument] argument before
 */
class ArgumentTeamMemberArgument : OfflinePlayerArgument() {

    override fun <S : Any> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        val team = context.getArgument("team", Team::class.java)

        team.allMembers
            .map { plugin.server.getOfflinePlayer(it) }
            .filter { it.nameOrUniqueId.startsWith(builder.remaining, true) }
            .forEach { builder.suggest(it.name) }

        return builder.buildFuture()
    }
}