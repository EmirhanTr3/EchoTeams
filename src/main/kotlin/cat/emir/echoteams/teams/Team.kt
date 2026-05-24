package cat.emir.echoteams.teams

import net.kyori.adventure.text.format.TextColor
import org.bukkit.OfflinePlayer
import java.time.Instant
import java.util.UUID

class Team(
    val id: String,
    val name: String,
    var owner: UUID,
    val admins: MutableSet<UUID>,
    val members: MutableSet<UUID>,
    val coins: Double = 0.0,
    val tag: String = name,
    val tagColor: TextColor = TextColor.color(255, 255, 255),
    val tagStyle: TagStyle = TagStyle.ROUND,
    val tagUnlocked: Boolean = false,
    val maxMembers: Int = 6,
    val pvpEnabled: Boolean = false,
    val allies: MutableSet<Team>,
    val createdAt: Instant
) {

    class TagStyle(val key: String, val start: String, val end: String) {
        companion object {
            val ROUND = TagStyle("ROUND", "(", ")")
            val SQUARE = TagStyle("SQUARE", "[", "]")
            val BRACES = TagStyle("BRACES", "{", "}")
            val ANGLE = TagStyle("ANGLE", "<", ">")
        }
    }

    val allMembers: Set<UUID>
        get() = admins + members + owner

    val size: Int
        get() = allMembers.size

    fun isOwner(target: OfflinePlayer): Boolean = owner == target.uniqueId
    fun isAdmin(target: OfflinePlayer): Boolean = admins.contains(target.uniqueId)
    fun isMember(target: OfflinePlayer): Boolean = members.contains(target.uniqueId)
    fun isInTeam(target: OfflinePlayer): Boolean = allMembers.contains(target.uniqueId)

    fun canModerate(target: OfflinePlayer): Boolean = isOwner(target) || isAdmin(target)

    @Throws(TeamException::class)
    private fun checkIfInTeam(target: OfflinePlayer): Boolean {
        if (isInTeam(target)) throw TeamException.notInTeam()
        return true
    }

    @Throws(TeamException::class)
    fun transferOwnership(player: OfflinePlayer? = null, target: OfflinePlayer) {
        checkIfInTeam(target)
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()

        admins -= target.uniqueId
        members -= target.uniqueId
        owner = target.uniqueId
    }

    @Throws(TeamException::class)
    fun promote(player: OfflinePlayer? = null, target: OfflinePlayer) {
        checkIfInTeam(target)
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(target)) throw TeamException.requiresOwner()
        }
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()
        if (isAdmin(target)) throw TeamException.cannotExecuteOnAdmin()

        members -= target.uniqueId
        admins += target.uniqueId
    }

    @Throws(TeamException::class)
    fun demote(player: OfflinePlayer? = null, target: OfflinePlayer) {
        checkIfInTeam(target)
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(target)) throw TeamException.requiresOwner()
        }
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()
        if (isMember(target)) throw TeamException.cannotExecuteOnMember()

        admins -= target.uniqueId
        members += target.uniqueId
    }

    @Throws(TeamException::class)
    fun kick(player: OfflinePlayer? = null, target: OfflinePlayer) {
        checkIfInTeam(target)
        if (player != null && checkIfInTeam(player)) {
            if (!canModerate(target)) throw TeamException.requiresAdminOrOwner()
            if (isAdmin(player) && isAdmin(target)) throw TeamException.cannotExecuteOnAdminAsAdmin()
        }
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()

        admins -= target.uniqueId
        members -= target.uniqueId
    }
}