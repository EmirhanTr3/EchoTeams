package cat.emir.echoteams.teams

import cat.emir.echoteams.EchoTeams
import org.bukkit.OfflinePlayer

val OfflinePlayer.team: Team?
    get() = EchoTeams.instance.teamManager.fromOfflinePlayer(this)

class TeamManager(val plugin: EchoTeams) {

    @Throws(TeamException::class)
    fun new(name: String, owner: OfflinePlayer): Team {
        val team = Team.create(name, owner)
        plugin.teamDatabase.insertTeam(team)
        return team
    }

    fun fromOfflinePlayer(player: OfflinePlayer): Team? {
        return plugin.teamDatabase.teams.values.find { it.isInTeam(player) }
    }

    fun fromId(id: String): Team? {
        return plugin.teamDatabase.teams[id]
    }

    fun fromName(name: String): Set<Team> {
        return plugin.teamDatabase.teams.values.filter { it.name == name }.toSet()
    }
}