package cat.emir.echoteams

import cat.emir.echolib.EchoPlugin
import cat.emir.echolib.PluginConfig
import cat.emir.echolib.command.CommandLib
import cat.emir.echolib.event.EventLoader
import cat.emir.echoteams.database.TeamDatabase
import cat.emir.echoteams.teams.TeamManager

class EchoTeams : EchoPlugin() {
    companion object {
        lateinit var instance: EchoTeams private set
    }

    val config = PluginConfig(this, "config.yml")
    val lang = PluginConfig(this, "lang.yml")
    val teamDatabase = TeamDatabase(this)
    val teamManager = TeamManager(this)

    override fun onEnable() {
        instance = this
        config.load()
        lang.load()
        teamDatabase.load()

        CommandLib.registerCommands(this, "cat.emir.echoteams.commands")
        EventLoader.registerEvents(this, "cat.emir.echoteams.events")
    }
}
