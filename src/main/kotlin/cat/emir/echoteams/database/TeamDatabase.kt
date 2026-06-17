package cat.emir.echoteams.database

import cat.emir.echolib.database.FileDatabase
import cat.emir.echoteams.EchoTeams
import cat.emir.echoteams.teams.Team
import com.google.gson.Gson
import io.leangen.geantyref.TypeToken
import net.kyori.adventure.text.format.TextColor
import java.sql.PreparedStatement
import java.time.Instant
import java.util.UUID

class TeamDatabase(val plugin: EchoTeams) : FileDatabase(plugin, "database") {
    private val gson = Gson()
    private val internalTeams = mutableMapOf<String, Team>()

    val teams: Map<String, Team>
        get() = internalTeams.toMap()

    private val CREATE_TABLE = """
        CREATE TABLE IF NOT EXISTS teams (
            id VARCHAR(36) PRIMARY KEY,
            name VARCHAR(64) NOT NULL,
            owner VARCHAR(36) NOT NULL,
            admins TEXT NOT NULL,
            members TEXT NOT NULL,
            level INTEGER NOT NULL,
            xp BIGINT NOT NULL,
            tag VARCHAR(64) NOT NULL,
            tag_color VARCHAR(16) NOT NULL,
            tag_style VARCHAR(32) NOT NULL,
            tag_enabled BOOLEAN NOT NULL,
            max_members INTEGER NOT NULL,
            pvp_enabled BOOLEAN NOT NULL,
            allies TEXT NOT NULL,
            created_at BIGINT NOT NULL
        );
    """.trimIndent()

    private val INSERT_TEAM = """
        INSERT INTO teams (
            id, name, owner, admins, members, level, xp, tag, tag_color, 
            tag_style, tag_enabled, max_members, pvp_enabled, allies, created_at
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """.trimIndent()

    private val DELETE_TEAM = "DELETE FROM teams WHERE id = ?"

    private val UPDATE_NAME = "UPDATE teams SET name = ? WHERE id = ?"
    private val UPDATE_OWNER = "UPDATE teams SET owner = ? WHERE id = ?"
    private val UPDATE_LEVEL = "UPDATE teams SET level = ? WHERE id = ?"
    private val UPDATE_XP = "UPDATE teams SET xp = ? WHERE id = ?"
    private val UPDATE_TAG = "UPDATE teams SET tag = ? WHERE id = ?"
    private val UPDATE_TAG_COLOR = "UPDATE teams SET tag_color = ? WHERE id = ?"
    private val UPDATE_TAG_STYLE = "UPDATE teams SET tag_style = ? WHERE id = ?"
    private val UPDATE_TAG_ENABLED = "UPDATE teams SET tag_enabled = ? WHERE id = ?"
    private val UPDATE_MAX_MEMBERS = "UPDATE teams SET max_members = ? WHERE id = ?"
    private val UPDATE_PVP_ENABLED = "UPDATE teams SET pvp_enabled = ? WHERE id = ?"

    private val UPDATE_ADMINS = "UPDATE teams SET admins = ? WHERE id = ?"
    private val UPDATE_MEMBERS = "UPDATE teams SET members = ? WHERE id = ?"
    private val UPDATE_ALLIES = "UPDATE teams SET allies = ? WHERE id = ?"

    private val SELECT_ALL_TEAMS = "SELECT * FROM teams"

    override fun load() {
        createTable()
        loadAllTeams()
    }

    private fun createTable() {
        connection.use { connection ->
            connection.prepareStatement(CREATE_TABLE).execute()
        }
    }

    private fun loadAllTeams() {
        val alliedIdsMap = mutableMapOf<String, List<String>>()

        val listType = object : TypeToken<List<String>>() {}.type

        connection.use { connection ->
            connection.prepareStatement(SELECT_ALL_TEAMS).use { statement ->
                val rs = statement.executeQuery()

                while (rs.next()) {
                    val id = rs.getString("id")

                    val name = rs.getString("name")
                    val owner = UUID.fromString(rs.getString("owner"))
                    val level = rs.getInt("level")
                    val xp = rs.getLong("xp")
                    val tag = rs.getString("tag")
                    val tagEnabled = rs.getBoolean("tag_enabled")
                    val maxMembers = rs.getInt("max_members")
                    val pvpEnabled = rs.getBoolean("pvp_enabled")

                    val tagColor = rs.getString("tag_color").split(";").let {
                        Team.TagColor(
                            TextColor.fromHexString(it[0]) ?: TextColor.color(0xFFD59D),
                            TextColor.fromHexString(it[1]) ?: TextColor.color(0xF4A261)
                        )
                    }
                    val tagStyle = Team.TagStyle.fromKey(rs.getString("tag_style"))
                        ?: Team.TagStyle.ROUND

                    val createdAt = Instant.ofEpochMilli(rs.getLong("created_at"))

                    val adminsJson = rs.getString("admins")
                    val adminsList: List<String> = gson.fromJson(adminsJson, listType) ?: emptyList()
                    val admins = adminsList.map { UUID.fromString(it) }.toMutableSet()

                    val membersJson = rs.getString("members")
                    val membersList: List<String> = gson.fromJson(membersJson, listType) ?: emptyList()
                    val members = membersList.map { UUID.fromString(it) }.toMutableSet()

                    val alliesJson = rs.getString("allies")
                    val alliesList: List<String> = gson.fromJson(alliesJson, listType) ?: emptyList()
                    alliedIdsMap[id] = alliesList

                    val team = Team(
                        id = id,
                        name = name,
                        owner = owner,
                        admins = admins,
                        members = members,
                        level = level,
                        xp = xp,
                        tag = tag,
                        tagColor = tagColor,
                        tagStyle = tagStyle,
                        tagEnabled = tagEnabled,
                        maxMembers = maxMembers,
                        pvpEnabled = pvpEnabled,
                        allies = mutableSetOf(),
                        createdAt = createdAt
                    )

                    internalTeams[id] = team
                }
            }
        }

        for ((teamId, allyIds) in alliedIdsMap) {
            val team = internalTeams[teamId] ?: continue

            for (allyId in allyIds) {
                val allyTeam = internalTeams[allyId]
                if (allyTeam != null) {
                    team.allies.add(allyTeam)
                }
            }
        }

        plugin.logger.info("Loaded ${internalTeams.size} teams.")
    }

    fun insertTeam(team: Team) {
        internalTeams[team.id] = team

        val adminsJson = gson.toJson(team.admins.map { it.toString() })
        val membersJson = gson.toJson(team.members.map { it.toString() })
        val alliesJson = gson.toJson(team.allies.map { it.id })

        plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable {
            dataSource.connection.use { connection ->
                connection.prepareStatement(INSERT_TEAM).use { statement ->
                    statement.setString(1, team.id)
                    statement.setString(2, team.name)
                    statement.setString(3, team.owner.toString())
                    statement.setString(4, adminsJson)
                    statement.setString(5, membersJson)
                    statement.setInt(6, team.level)
                    statement.setLong(7, team.xp)
                    statement.setString(8, team.tag)
                    statement.setString(9, team.tagColor.toString())
                    statement.setString(10, team.tagStyle.key)
                    statement.setBoolean(11, team.tagEnabled)
                    statement.setInt(12, team.maxMembers)
                    statement.setBoolean(13, team.pvpEnabled)
                    statement.setString(14, alliesJson)
                    statement.setLong(15, team.createdAt.toEpochMilli())

                    statement.executeUpdate()
                }
            }
        })
    }

    fun deleteTeam(teamId: String) {
        val deletedTeam = internalTeams.remove(teamId) ?: return

        for (allyTeam in deletedTeam.allies) {
            if (allyTeam.allies.remove(deletedTeam)) {
                updateAllies(allyTeam)
            }
        }

        plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable {
            dataSource.connection.use { connection ->
                connection.prepareStatement(DELETE_TEAM).use { statement ->
                    statement.setString(1, teamId)
                    statement.executeUpdate()
                }
            }
        })
    }

    private fun executeUpdateAsync(sql: String, teamId: String, bindValues: (PreparedStatement) -> Unit) {
        plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable {
            connection.use { connection ->
                connection.prepareStatement(sql).use { statement ->
                    bindValues(statement)
                    statement.setString(2, teamId)
                    statement.executeUpdate()
                }
            }
        })
    }

    fun updateName(team: Team, newName: String) {
        executeUpdateAsync(UPDATE_NAME, team.id) { it.setString(1, newName) }
    }

    fun updateOwner(team: Team, newOwner: UUID) {
        executeUpdateAsync(UPDATE_OWNER, team.id) { it.setString(1, newOwner.toString()) }
    }

    fun updateLevel(team: Team, level: Int) {
        executeUpdateAsync(UPDATE_LEVEL, team.id) { it.setInt(1, level) }
    }

    fun updateXP(team: Team, xp: Long) {
        executeUpdateAsync(UPDATE_XP, team.id) { it.setLong(1, xp) }
    }

    fun updateTag(team: Team, newTag: String) {
        executeUpdateAsync(UPDATE_TAG, team.id) { it.setString(1, newTag) }
    }

    fun updateTagEnabled(team: Team, isEnabled: Boolean) {
        executeUpdateAsync(UPDATE_TAG_ENABLED, team.id) { it.setBoolean(1, isEnabled) }
    }

    fun updateMaxMembers(team: Team, newMax: Int) {
        executeUpdateAsync(UPDATE_MAX_MEMBERS, team.id) { it.setInt(1, newMax) }
    }

    fun updatePvpEnabled(team: Team, isEnabled: Boolean) {
        executeUpdateAsync(UPDATE_PVP_ENABLED, team.id) { it.setBoolean(1, isEnabled) }
    }

    fun updateTagColor(team: Team, newColor: Team.TagColor) {
        executeUpdateAsync(UPDATE_TAG_COLOR, team.id) { it.setString(1, newColor.toString()) }
    }

    fun updateTagStyle(team: Team, newStyle: Team.TagStyle) {
        executeUpdateAsync(UPDATE_TAG_STYLE, team.id) { it.setString(1, newStyle.key) }
    }

    fun updateAdmins(team: Team) {
        val json = gson.toJson(team.admins.map { it.toString() })
        executeUpdateAsync(UPDATE_ADMINS, team.id) { it.setString(1, json) }
    }

    fun updateMembers(team: Team) {
        val json = gson.toJson(team.members.map { it.toString() })
        executeUpdateAsync(UPDATE_MEMBERS, team.id) { it.setString(1, json) }
    }

    fun updateAllies(team: Team) {
        val alliedIds = team.allies.map { it.id }
        val json = gson.toJson(alliedIds)

        executeUpdateAsync(UPDATE_ALLIES, team.id) { it.setString(1, json) }
    }
}