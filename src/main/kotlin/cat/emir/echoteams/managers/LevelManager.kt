package cat.emir.echoteams.managers

import cat.emir.echoteams.EchoTeams
import kotlin.math.pow
import kotlin.math.roundToLong

class LevelManager(val plugin: EchoTeams) {
    private val MAX_LEVEL = 50
    private val BASE_XP = 500
    private val CURVE_EXPONENT = 1.5

    fun load() {
        plugin.server.scheduler.runTaskTimer(plugin, Runnable {
            plugin.teamDatabase.teams.values
                .filter { it.allOnlineMembers.isNotEmpty() }
                .forEach { it.addXP(it.allOnlineMembers.size.toLong()) }
        }, 0, 1200)
    }

    fun getXpToNextLevel(currentLevel: Int): Long {
        if (currentLevel >= MAX_LEVEL) return 0L

        val requiredXp = BASE_XP * currentLevel.toDouble().pow(CURVE_EXPONENT)

        return requiredXp.roundToLong()
    }

    fun getTotalCumulativeXp(targetLevel: Int): Long {
        if (targetLevel <= 1) return 0L

        var totalXp = 0L
        for (level in 1 until targetLevel) {
            totalXp += getXpToNextLevel(level)
        }

        return totalXp
    }
}