package cat.emir.echoteams.teams

import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.Constants
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.api.events.AllyChatEvent
import cat.emir.echoteams.api.events.TeamChatEvent
import cat.emir.echoteams.commands.team.admin.AdminSocialSpyCommand
import cat.emir.echoteams.commands.team.ally.AllyChatCommand
import cat.emir.echoteams.dialogs.DisbandDialog
import cat.emir.echoteams.dialogs.TransferDialog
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
    @JvmField var level: Int = 1,
    @JvmField var xp: Long = 0,
    var tag: String = name,
    var tagColor: TagColor = TagColor(TextColor.color(0xFFD59D), TextColor.color(0xF4A261)),
    var tagStyle: TagStyle = TagStyle.ROUND,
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

    val isTagUnlocked: Boolean
        get() = level >= plugin.config.rootNode.node("tag", "required_level").int

    val fullTag: String
        get() = "<${tagColor.outside.asHexString()}>${tagStyle.start}<${tagColor.inside.asHexString()}>$tag</${tagColor.inside.asHexString()}>${tagStyle.end}</${tagColor.outside.asHexString()}>"

    object TagColorPresets {
        val DEFAULT = TagColor(0xFFD59D, 0xF4A261)

        fun values() = listOf("DEFAULT" to DEFAULT)
    }

    class TagColor(val inside: TextColor, val outside: TextColor) {
        constructor(inside: Int, outside: Int) :
            this(TextColor.color(inside), TextColor.color(outside))

        override fun toString(): String {
            return inside.asHexString() + ";" + outside.asHexString()
        }
    }

    class TagStyle(val key: String, val start: String, val end: String) {
        companion object {
            val ROUND = TagStyle("ROUND", "(", ")")
            val SQUARE = TagStyle("SQUARE", "[", "]")
            val BRACES = TagStyle("BRACES", "{", "}")
            val ANGLE = TagStyle("ANGLE", "<", ">")

            private val VALUES = listOf(ROUND, SQUARE, BRACES, ANGLE)

            fun fromKey(searchKey: String): TagStyle? {
                return VALUES.find { it.key == searchKey }
            }

            fun values(): List<TagStyle> = VALUES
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
    fun isInTeam(uuid: UUID): Boolean = allMembers.contains(uuid)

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
    fun disband(player: Player, dialogConfirmed: Boolean = false) {
        checkIfInTeam(player)
        if (!isOwner(player)) throw TeamException.requiresOwner()

        if (!dialogConfirmed) {
            DisbandDialog(this).open(player)
            return
        }

        database.deleteTeam(this.id)
    }

    @Throws(TeamException::class)
    fun adminDisband(admin: Player, dialogConfirmed: Boolean = false) {
        if (!dialogConfirmed) {
            DisbandDialog(this, true).open(admin)
            return
        }

        database.deleteTeam(this.id)
    }

    @Throws(TeamException::class)
    fun rename(player: Player?, name: String) {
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
    fun transferOwnership(player: Player, target: OfflinePlayer, dialogConfirmed: Boolean = false) {
        checkIfInTeam(player)
        checkIfInTeam(target)
        if (!isOwner(player)) throw TeamException.requiresOwner()
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()

        if (!dialogConfirmed) {
            TransferDialog(this, target).open(player)
            return
        }

        admins -= target.uniqueId
        admins += owner
        members -= target.uniqueId
        owner = target.uniqueId
        database.updateOwner(this, target.uniqueId)
        database.updateAdmins(this)
    }

    @Throws(TeamException::class)
    fun adminTransferOwnership(admin: Player, target: OfflinePlayer, dialogConfirmed: Boolean = false) {
        checkIfInTeam(target)
        if (isOwner(target)) throw TeamException.cannotExecuteOnOwner()

        if (!dialogConfirmed) {
            TransferDialog(this, target, true).open(admin)
            return
        }

        admins -= target.uniqueId
        admins += owner
        members -= target.uniqueId
        owner = target.uniqueId
        database.updateOwner(this, target.uniqueId)
        database.updateAdmins(this)
    }

    @Throws(TeamException::class)
    fun promote(player: Player? = null, target: OfflinePlayer) {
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
    fun demote(player: Player? = null, target: OfflinePlayer) {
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
    fun kick(player: Player? = null, target: OfflinePlayer) {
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
    fun leave(player: Player) {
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
    fun invite(player: Player? = null, target: OfflinePlayer) {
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
    fun ally(player: Player? = null, targetTeam: Team): Byte {
        if (allies.contains(targetTeam)) throw TeamException.Ally.alreadyAllied()
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        if (id == targetTeam.id) throw TeamException.Ally.cannotAllySelf()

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
    fun unally(player: Player?, targetTeam: Team) {
        if (!allies.contains(targetTeam)) throw TeamException.Ally.notAllied()
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        targetTeam.allies.remove(this)
        allies.remove(targetTeam)
        database.updateAllies(this)
        database.updateAllies(targetTeam)
    }

    @Throws(TeamException::class)
    fun changeTag(player: Player? = null, newTag: String) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tag = newTag
        database.updateTag(this, newTag)
    }

    @Throws(TeamException::class)
    fun toggleTag(player: Player? = null, toggle: Boolean) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tagEnabled = toggle
        database.updateTagEnabled(this, toggle)
    }

    @Throws(TeamException::class)
    fun changeTagColor(player: Player? = null, color: TagColor) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tagColor = color
        database.updateTagColor(this, color)
    }

    @Throws(TeamException::class)
    fun changeTagStyle(player: Player? = null, style: TagStyle) {
        if (player != null && checkIfInTeam(player)) {
            if (!isOwner(player)) throw TeamException.requiresOwner()
        }

        tagStyle = style
        database.updateTagStyle(this, style)
    }

    @Throws(TeamException::class)
    fun togglePvp(player: Player? = null, toggle: Boolean) {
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

    fun setLevel(level: Int) {
        this.level = level
        database.updateLevel(this, level)
    }

    fun setXP(xp: Long) {
        this.xp = xp
        database.updateXP(this, xp)
    }

    @Throws(TeamException::class)
    fun forceJoin(target: OfflinePlayer) {
        if (target.team != null) throw TeamException.alreadyInATeam()

        members += target.uniqueId
        database.updateMembers(this)
    }

    fun addXP(xp: Long) {
        this.xp += xp

        if (level < plugin.levelManager.MAX_LEVEL) {
            val requiredXp = plugin.levelManager.getXpToNextLevel(level)

            if (this.xp >= requiredXp) {
                level++
                this.xp -= requiredXp

                database.updateLevel(this, level)

                val tagRequiredLevel = plugin.config.rootNode.node("tag", "required_level").int
                sendMessage(plugin.lang.get("level_up_announcement", listOf("level" to level.toString())))
                if (level == tagRequiredLevel) {
                    sendMessage(plugin.lang.get("level_up_unlocked_tag_hint", listOf()))
                }
            }
        }

        database.updateXP(this, this.xp)
    }

    fun sendMessage(message: Component) {
        allOnlineMembers.forEach {
            it.sendMessage(message)
        }
    }

    fun sendTeamChatMessage(player: Player?, message: Component) {
        sendTeamChatMessage(player, PlainTextComponentSerializer.plainText().serialize(message))
    }

    fun sendTeamChatMessage(player: Player?, message: String) {
        val event = TeamChatEvent(player, this, message)
        plugin.server.pluginManager.callEvent(event)
        if (event.isCancelled) return

        sendMessage(plugin.lang.get("team_chat_format").toComponent(
            Placeholder.unparsed("player", player?.name ?: "Server"),
            Placeholder.component("message", PlainTextComponentSerializer.plainText().deserialize(message))
        ))

        sendSocialSpyMessage(plugin.lang.get("admin_social_spy_team_chat_format").toComponent(
            Placeholder.unparsed("team", name),
            Placeholder.unparsed("player", player?.name ?: "Server"),
            Placeholder.component("message", PlainTextComponentSerializer.plainText().deserialize(message))
        ))
    }

    fun sendAllyChatMessage(player: Player, allyTeam: Team, message: Component) {
        sendAllyChatMessage(player, allyTeam, PlainTextComponentSerializer.plainText().serialize(message))
    }

    fun sendAllyChatMessage(player: Player, allyTeam: Team, message: String) {
        val event = AllyChatEvent(player, this, allyTeam, message)
        plugin.server.pluginManager.callEvent(event)
        if (event.isCancelled) return

        (allOnlineMembers + allyTeam.allOnlineMembers).forEach {
            it.sendMessage(plugin.lang.get("ally_chat_format").toComponent(
                Placeholder.unparsed("team", name),
                Placeholder.unparsed("target_team", allyTeam.name),
                Placeholder.unparsed("player", player.name),
                Placeholder.component("message", PlainTextComponentSerializer.plainText().deserialize(message))
            ))
        }

        sendSocialSpyMessage(plugin.lang.get("admin_social_spy_ally_chat_format").toComponent(
            Placeholder.unparsed("team", name),
            Placeholder.unparsed("target_team", allyTeam.name),
            Placeholder.unparsed("player", player.name),
            Placeholder.component("message", PlainTextComponentSerializer.plainText().deserialize(message))
        ))
    }

    private fun sendSocialSpyMessage(message: Component) {
        plugin.server.consoleSender.sendMessage(message)

        for (uuid in AdminSocialSpyCommand.toggledPlayers) {
            if (isInTeam(uuid)) continue
            val player = plugin.server.getPlayer(uuid) ?: continue

            if (!player.hasPermission(Constants.ADMIN_PERMISSION)) {
                AllyChatCommand.toggledPlayers.remove(player.uniqueId)
                continue
            }

            player.sendMessage(message)
        }
    }
}