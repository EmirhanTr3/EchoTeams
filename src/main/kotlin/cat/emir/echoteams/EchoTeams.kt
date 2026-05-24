package cat.emir.echoteams

import cat.emir.echolib.EchoPlugin
import cat.emir.echolib.PluginConfig
import cat.emir.echolib.command.CommandLib
import cat.emir.echolib.utils.ClassUtils
import cat.emir.echoteams.teams.TeamManager
import org.bukkit.Bukkit
import org.bukkit.event.Listener

class EchoTeams : EchoPlugin() {
    companion object {
        lateinit var instance: EchoTeams
            private set
    }

    val config = PluginConfig(this)
    val teamManager = TeamManager(this)

    override fun onEnable() {
        instance = this
        config.load()

        CommandLib.registerCommands(this, "cat.emir.echoteams.commands")

        ClassUtils.findClasses(
            this,
            "cat.emir.echogen.events",
            { it.implementsInterface(Listener::class.java) },
            {
                val event = it.loadClass().constructors[0].newInstance(this) as Listener
                Bukkit.getPluginManager().registerEvents(event, this)
            }
        )
    }
}
