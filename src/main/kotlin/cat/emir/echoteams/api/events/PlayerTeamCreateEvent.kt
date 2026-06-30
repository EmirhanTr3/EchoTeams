package cat.emir.echoteams.api.events

import cat.emir.echoteams.teams.Team
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

class PlayerTeamCreateEvent(
    player: Player,
    val team: Team
) : PlayerEvent(player) {
    companion object {
        val HANDLER_LIST: HandlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList {
            return HANDLER_LIST
        }
    }

    override fun getHandlers(): HandlerList {
        return HANDLER_LIST
    }
}