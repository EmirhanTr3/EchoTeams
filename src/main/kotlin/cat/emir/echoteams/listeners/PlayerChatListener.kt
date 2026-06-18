package cat.emir.echoteams.listeners

import cat.emir.echolib.event.EchoEvent
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.commands.team.ally.AllyChatCommand
import cat.emir.echoteams.commands.team.ChatCommand
import cat.emir.echoteams.teams.team
import io.papermc.paper.event.player.AsyncChatEvent
import org.bukkit.event.EventHandler

class PlayerChatListener(plugin: EchoTeams) : EchoEvent(plugin) {

    @EventHandler
    fun onChatEvent(event: AsyncChatEvent) {
        val player = event.player
        val message = event.message()

        if (AllyChatCommand.toggledPlayers.contains(player.uniqueId)) {
            val team = player.team
            val targetTeam = AllyChatCommand.toggledPlayers[player.uniqueId]

            if (team == null || targetTeam == null || !team.allies.contains(targetTeam)) {
                AllyChatCommand.toggledPlayers.remove(player.uniqueId)
                return
            }

            team.sendAllyChatMessage(player, targetTeam, message)

        } else if (ChatCommand.toggledPlayers.contains(player.uniqueId)) {
            val team = player.team

            if (team == null) {
                ChatCommand.toggledPlayers.remove(player.uniqueId)
                return
            }

            team.sendTeamChatMessage(player, message)
            event.isCancelled = true
        }
    }
}