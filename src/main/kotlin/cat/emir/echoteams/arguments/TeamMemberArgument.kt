package cat.emir.echoteams.arguments

import cat.emir.echoteams.teams.team
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.entity.Player
import java.util.concurrent.CompletableFuture
import kotlin.text.startsWith

class TeamMemberArgument(
    /**
     * if true, suggests all team members
     * if false, suggests anyone BUT team members
     */
    val onlyInTeam: Boolean = true
) : OfflinePlayerArgument() {

    override fun <S : Any> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        val source = context.source as CommandSourceStack
        val player = source.sender
        if (player !is Player) return builder.buildFuture()
        val team = player.team ?: return builder.buildFuture()

        if (onlyInTeam) {
            team.allMembers
                .map { plugin.server.getOfflinePlayer(it) }
                .filter { it.nameOrUniqueId.startsWith(builder.remaining, true) }
                .forEach { builder.suggest(it.name) }
        } else {
            plugin.server.onlinePlayers
                .filter { !team.isInTeam(player) }
                .filter { it.name.startsWith(builder.remaining, true) }
                .forEach { builder.suggest(it.name) }
        }

        return builder.buildFuture()
    }
}