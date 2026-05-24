package cat.emir.echoteams.teams

import cat.emir.echoteams.EchoTeams
import net.kyori.adventure.text.format.TextColor
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import java.time.Instant

val OfflinePlayer.team: Team?
    get() = EchoTeams.instance.teamManager.fromOfflinePlayer(this)

class TeamManager(val plugin: EchoTeams) {

    private fun generateId(): String {
        val charPool = ('A'..'Z') + ('0'..'9')
        return (1..8).joinToString("") { charPool.random().toString() }
    }

    fun new(name: String, owner: OfflinePlayer): Team {
        return Team(
            id = generateId(),
            name = name,
            owner = owner.uniqueId,
            admins = mutableSetOf(),
            members = mutableSetOf(),
            allies = mutableSetOf(),
            createdAt = Instant.now()
        )
    }

    fun fromOfflinePlayer(player: OfflinePlayer): Team? {
        //TODO: this should check database and the team should be constructed with database value
        if (!player.isOnline) return null

        return Team(
            id = "",
            name = "",
            owner = player.uniqueId,
            admins = mutableSetOf(),
            members = mutableSetOf(),
            coins = 0.0,
            tag = "",
            tagColor = TextColor.color(255, 255, 255),
            tagStyle = Team.TagStyle.ROUND,
            tagUnlocked = false,
            maxMembers = 6,
            pvpEnabled = false,
            allies = mutableSetOf(),
            createdAt = Instant.now()
        )
    }

    fun fromId(id: String): Team? {
        //TODO: this should check database and the team should be constructed with database value

        return Team(
            id = id,
            name = "",
            owner = Bukkit.getOfflinePlayer("FemboyEmir").uniqueId,
            admins = mutableSetOf(),
            members = mutableSetOf(),
            coins = 0.0,
            tag = "",
            tagColor = TextColor.color(255, 255, 255),
            tagStyle = Team.TagStyle.ROUND,
            tagUnlocked = false,
            maxMembers = 6,
            pvpEnabled = false,
            allies = mutableSetOf(),
            createdAt = Instant.now()
        )
    }

    fun fromName(name: String): Team? {
        //TODO: this should check database and the team should be constructed with database value

        return Team(
            id = "",
            name = name,
            owner = Bukkit.getOfflinePlayer("FemboyEmir").uniqueId,
            admins = mutableSetOf(),
            members = mutableSetOf(),
            coins = 0.0,
            tag = "",
            tagColor = TextColor.color(255, 255, 255),
            tagStyle = Team.TagStyle.ROUND,
            tagUnlocked = false,
            maxMembers = 6,
            pvpEnabled = false,
            allies = mutableSetOf(),
            createdAt = Instant.now()
        )
    }
}