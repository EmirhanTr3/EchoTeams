package cat.emir.echoteams.teams

import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.EchoTeams
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.time.Instant
import java.util.UUID

class Team(
    val id: String,
    var name: String,
    var owner: UUID,
    val admins: MutableSet<UUID>,
    val members: MutableSet<UUID>,
    @JvmField var coins: Double = 0.0,
    var tag: String = name,
    var tagColor: TextColor = TextColor.color(255, 255, 255),
    var tagStyle: TagStyle = TagStyle.ROUND,
    var tagUnlocked: Boolean = false,
    var tagEnabled: Boolean = false,
    @JvmField var maxMembers: Int = 6,
    var pvpEnabled: Boolean = false,
    val allies: MutableSet<Team>,
    val createdAt: Instant
) {
    val plugin = EchoTeams.instance
    private val database = plugin.teamDatabase

    private val invites = mutableSetOf<UUID>()
    private val allyRequests = mutableSetOf<Team>()

    /**
     * also returns true if shop is disabled
     */
    val isTagUnlocked: Boolean
        get() = tagUnlocked || !plugin.config.rootNode.node("shop", "enabled").boolean

    val fullTag: String
        get() = "<${tagColor.asHexString()}>${tagStyle.start}$tag${tagStyle.end}</${tagColor.asHexString()}>"

    class TagStyle(val key: String, val start: String, val end: String) {
        companion object {
            val ROUND = TagStyle("ROUND", "(", ")")
            val SQUARE = TagStyle("SQUARE", "[", "]")
            val BRACES = TagStyle("BRACES", "{", "}")
            val ANGLE = TagStyle("ANGLE", "<", ">")

            private val VALUES = listOf(ROUND, SQUARE, BRACES, ANGLE)

            fun fromKey(searchKey: String): TagStyle {
                return VALUES.find { it.key == searchKey } ?: ROUND
            }
        }
    }

    val allMembers: Set<UUID>
        get() = admins + members + owner

    val allOnlineMembers: Set<Player>
        get() = allMembers
            .mapNotNull { plugin.server.getPlayer(it) }
            .toSet()

    val size: Int
        get() = allMembers.size

    fun isOwner(target: OfflinePlayer): Boolean = owner == target.uniqueId
    fun isAdmin(target: OfflinePlayer): Boolean = admins.contains(target.uniqueId)
    fun isMember(target: OfflinePlayer): Boolean = members.contains(target.uniqueId)
    fun isInTeam(target: OfflinePlayer): Boolean = allMembers.contains(target.uniqueId)

    fun canModerate(target: OfflinePlayer): Boolean = isOwner(target) || isAdmin(target)

    @Throws(TeamException::class)
    private fun checkIfInTeam(target: OfflinePlayer): Boolean {
        if (!isInTeam(target)) throw TeamException.notInTeam()
        return true
    }

    companion object {
        private fun generateId(): String {
            val charPool = ('A'..'Z') + ('0'..'9')
            return (1..8).joinToString("") { charPool.random().toString() }
        }

        @Throws(TeamException::class)
        private fun checkNameRules(name: String) {
            val plugin = EchoTeams.instance
            val rootNode = plugin.config.rootNode
            if (name.length < rootNode.node("name", "min_length").int) throw TeamException.Create.tooShort()
            if (name.length > rootNode.node("name", "max_length").int) throw TeamException.Create.tooLong()
            if (!name.matches(Regex(rootNode.node("name", "regex").string!!))) throw TeamException.Create.invalidCharacters()
            if (rootNode.node("name", "unique").boolean) {
                if (plugin.teamDatabase.teams.values.any { it.name == name }) throw TeamException.nameAlreadyExists()
            }
        }

        /**
         * SHOULDNT BE USED TO CREATE A NEW TEAM, THIS DOES **NOT** ADD IN DATABASE
         * USE [TeamManager.new] INSTEAD
         */
        @Throws(TeamException::class)
        fun create(name: String, owner: OfflinePlayer, force: Boolean = false): Team {
            if (owner.team != null) throw TeamException.alreadyInATeam()

            if (!force) {
                checkNameRules(name)
            }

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
    }

    @Throws(TeamException::class)
    fun disband(player: OfflinePlayer?) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        database.deleteTeam(this.id)
    }

    @Throws(TeamException::class)
    fun rename(player: OfflinePlayer?, name: String) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
            checkNameRules(name)
        }

        this.name = name
        database.updateName(this, name)
        if (!plugin.config.rootNode.node("tag", "independent").boolean) {
            this.tag = name
            database.updateTag(this, name)
        }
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
        database.updateOwner(this, target.uniqueId)
    }

    @Throws(TeamException::class)
    fun promote(player: OfflinePlayer? = null, target: OfflinePlayer) {
        checkIfInTeam(target)
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()
        if (isAdmin(target)) throw TeamException.cannotExecuteOnAdmin()

        members -= target.uniqueId
        admins += target.uniqueId
        database.updateAdmins(this)
        database.updateMembers(this)
    }

    @Throws(TeamException::class)
    fun demote(player: OfflinePlayer? = null, target: OfflinePlayer) {
        checkIfInTeam(target)
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()
        if (isMember(target)) throw TeamException.cannotExecuteOnMember()

        admins -= target.uniqueId
        members += target.uniqueId
        database.updateAdmins(this)
        database.updateMembers(this)
    }

    @Throws(TeamException::class)
    fun kick(player: OfflinePlayer? = null, target: OfflinePlayer) {
        checkIfInTeam(target)
        if (player != null && checkIfInTeam(player)) {
            if (!canModerate(player)) throw TeamException.requiresAdminOrOwner()
            if (isAdmin(player) && isAdmin(target)) throw TeamException.cannotExecuteOnAdminAsAdmin()
        }
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()

        if (isAdmin(target)) {
            admins -= target.uniqueId
            database.updateAdmins(this)
        } else {
            members -= target.uniqueId
            database.updateMembers(this)
        }
    }

    @Throws(TeamException::class)
    fun leave(player: OfflinePlayer) {
        if (player.team == null) throw TeamException.notInTeam()
        checkIfInTeam(player)
        if (isOwner(player)) throw TeamException.Leave.cannotLeaveAsOwner()

        if (isAdmin(player)) {
            admins -= player.uniqueId
            database.updateAdmins(this)
        } else {
            members -= player.uniqueId
            database.updateMembers(this)
        }
    }

    @Throws(TeamException::class)
    fun invite(player: OfflinePlayer? = null, target: OfflinePlayer) {
        if (target.team != null) throw TeamException.alreadyInATeam()
        if (player != null && checkIfInTeam(player)) {
            if (!canModerate(player)) throw TeamException.requiresAdminOrOwner()
        }
        if (size >= maxMembers) throw TeamException.Invite.teamFull()
        if (invites.contains(target.uniqueId)) throw TeamException.Invite.alreadyInvited()

        invites.add(target.uniqueId)
    }

    @Throws(TeamException::class)
    fun acceptInvite(target: OfflinePlayer) {
        if (target.team != null) throw TeamException.alreadyInATeam()
        if (size >= maxMembers) throw TeamException.Invite.teamFull()
        if (!invites.contains(target.uniqueId)) throw TeamException.Invite.notInvited()

        invites.remove(target.uniqueId)
        members += target.uniqueId
        database.updateMembers(this)
    }

    @Throws(TeamException::class)
    fun declineInvite(target: OfflinePlayer) {
        if (target.team != null) throw TeamException.alreadyInATeam()
        if (!invites.contains(target.uniqueId)) throw TeamException.Invite.notInvited()

        invites.remove(target.uniqueId)
    }

    /**
     * returns 0 if sent request
     *
     * returns 1 if accepted request
     */
    @Throws(TeamException::class)
    fun ally(player: OfflinePlayer? = null, targetTeam: Team): Byte {
        if (allies.contains(targetTeam)) throw TeamException.Ally.alreadyAllied()
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        if (allyRequests.contains(targetTeam)) {
            throw TeamException.Ally.alreadyRequested()
        } else if (targetTeam.allyRequests.contains(this)) {
            targetTeam.allyRequests.remove(this)
            targetTeam.allies.add(this)
            allies.add(targetTeam)
            database.updateAllies(this)
            database.updateAllies(targetTeam)
            return 1
        } else {
            allyRequests.add(targetTeam)
            return 0
        }
    }

    @Throws(TeamException::class)
    fun unally(player: OfflinePlayer?, targetTeam: Team) {
        if (!allies.contains(targetTeam)) throw TeamException.Ally.notAllied()
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.Ally.alreadyRequested()
        }

        targetTeam.allies.remove(this)
        allies.remove(targetTeam)
        database.updateAllies(this)
        database.updateAllies(targetTeam)
    }

    @Throws(TeamException::class)
    fun changeTag(player: OfflinePlayer? = null, newTag: String) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tag = newTag
        database.updateTag(this, newTag)
    }

    @Throws(TeamException::class)
    fun unlockTag(player: OfflinePlayer? = null) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tagUnlocked = true
        database.updateTagUnlocked(this, true)
    }

    @Throws(TeamException::class)
    fun toggleTag(player: OfflinePlayer? = null, toggle: Boolean) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tagEnabled = toggle
        database.updateTagEnabled(this, toggle)
    }

    @Throws(TeamException::class)
    fun changeTagColor(player: OfflinePlayer? = null, color: TextColor) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tagColor = color
        database.updateTagColor(this, color)
    }

    @Throws(TeamException::class)
    fun changeTagStyle(player: OfflinePlayer? = null, style: TagStyle) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tagStyle = style
        database.updateTagStyle(this, style)
    }

    @Throws(TeamException::class)
    fun togglePvp(player: OfflinePlayer? = null, toggle: Boolean) {
        if (player != null && checkIfInTeam(player)) {
            if (!canModerate(player)) throw TeamException.requiresAdminOrOwner()
        }

        pvpEnabled = toggle
        database.updatePvpEnabled(this, toggle)
    }

    fun setMaxMembers(maxMembers: Int) {
        this.maxMembers = maxMembers
        database.updateMaxMembers(this, maxMembers)
    }

    fun setCoins(coins: Double) {
        this.coins = coins
        database.updateCoins(this, coins)
    }

    fun sendTeamChatMessage(player: Player, message: Component) {
        sendTeamChatMessage(player, PlainTextComponentSerializer.plainText().serialize(message))
    }

    fun sendTeamChatMessage(player: Player, message: String) {
        allOnlineMembers.forEach {
            it.sendMessage(plugin.lang.get("team_chat_format").toComponent(
                Placeholder.unparsed("player", player.name),
                Placeholder.component("message", PlainTextComponentSerializer.plainText().deserialize(message))
            ))
        }
    }
}