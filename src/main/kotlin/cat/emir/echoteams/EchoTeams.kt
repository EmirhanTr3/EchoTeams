package cat.emir.echoteams

import cat.emir.echolib.EchoPlugin
import cat.emir.echolib.Language
import cat.emir.echolib.PluginConfig
import cat.emir.echolib.command.CommandLib
import cat.emir.echolib.command.getPlayer
import cat.emir.echolib.event.EventLoader
import cat.emir.echolib.theme.ThemeManager
import cat.emir.echoteams.commands.TeamCommand
import cat.emir.echoteams.database.TeamDatabase
import cat.emir.echoteams.managers.LevelManager
import cat.emir.echoteams.teams.TeamManager
import cat.emir.echoteams.teams.team
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.tree.CommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.entity.Player
import java.text.DecimalFormat


/**
 * returns the executor player if present, and has a team
 */
fun CommandContext<CommandSourceStack>.getPlayerIfTeam(): Player? {
    val player = this.getPlayer() ?: return null
    val team = player.team
    if (team == null) {
        this.source.sender.sendMessage(
            EchoTeams.instance.lang.get("errors.not_in_team", listOf("target" to player.name)))
        return null
    }
    return player
}

fun Number.withCommas(): String {
    return DecimalFormat("#,###").format(this)
}

class EchoTeams : EchoPlugin() {
    companion object {
        lateinit var instance: EchoTeams private set
    }

    val config = PluginConfig(this, "config.yml")
    val lang = Language(this, "lang.yml")
    val teamDatabase = TeamDatabase(this)
    val levelManager = LevelManager(this)
    val teamManager = TeamManager(this)

    override fun onEnable() {
        instance = this
        config.load()
        lang.load()
        teamDatabase.load()
        levelManager.load()

        ThemeManager.builder(this)
            .addColor("primary", 0xF4A261)
            .addColor("secondary", 0xFFD59D)
            .addColor("success", 0x6EEB83)
            .addColor("warning", 0xFFCC3F)
            .addColor("error", 0xF06D78)
            .addColor("fatal", 0xC2404B)
            .build()

        CommandLib.registerCommands(this, "cat.emir.echoteams.commands")
        EventLoader.registerEvents(this, "cat.emir.echoteams.listeners")

        printCommandTree(TeamCommand(this).getCommand().build())

    }

    private fun printCommandTree(root: CommandNode<*>) {
        logger.info(root.name + " (" + root::class.java.getSimpleName() + ")")
        val children: List<CommandNode<*>> = root.getChildren().toList()
        for (i in children.indices) {
            val isLast = (i == children.size - 1)
            printNode(children[i], "", isLast)
        }
    }

    private fun printNode(node: CommandNode<*>, prefix: String?, isLast: Boolean) {
        logger.info(
            prefix + (if (isLast) "└── " else "├── ") + node.name + " (" + node::class.java.getSimpleName() + ")"
        )
        val childPrefix = prefix + (if (isLast) "    " else "│   ")
        val children: List<CommandNode<*>> = node.getChildren().toList()
        for (i in children.indices) {
            val isChildLast = (i == children.size - 1)
            printNode(children[i], childPrefix, isChildLast)
        }
    }

    /**
     * @return time it took to reload
     */
    fun reload(): Long {
        val start = System.currentTimeMillis()

        config.load()
        lang.load()

        val time = System.currentTimeMillis() - start
        logger.info("Reloaded in ${time}ms")
        return time
    }
}
