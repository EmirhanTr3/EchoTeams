package cat.emir.echoteams.api.events

import cat.emir.echoteams.teams.Team
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

class AllyChatEvent(
    val executor: Player?,
    val senderTeam: Team,
    val receiverTeam: Team,
    val message: String
) : Event(), Cancellable {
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

    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }
}