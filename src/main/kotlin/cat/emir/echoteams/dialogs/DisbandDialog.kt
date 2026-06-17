package cat.emir.echoteams.dialogs

import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.teams.Team
import cat.emir.echoteams.teams.TeamException
import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback
import io.papermc.paper.registry.data.dialog.body.DialogBody
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.text.event.ClickCallback
import org.bukkit.entity.Player

@Suppress("UnstableApiUsage")
class DisbandDialog(val team: Team) {

    fun open(player: Player) {
        player.showDialog(Dialog.create { dialog -> dialog.empty()
            .base(DialogBase.builder("<error>Confirm Team Disband</error>".toComponent())
                .body(listOf(
                    DialogBody.plainMessage("<primary>By clicking on <success>Confirm</success> you are confirming deletion of your team <secondary>${team.name}</secondary>.</primary>".toComponent(), 400),
                    DialogBody.plainMessage("<primary>This decision is <u><secondary>final</secondary></u> and cannot be reversed.</primary>".toComponent(), 400)
                ))
                .build()
            )
            .type(DialogType.confirmation(
                ActionButton.builder("<success>Confirm</success>".toComponent())
                    .tooltip("<success>Click to disband team.</success>".toComponent())
                    .action(DialogAction.customClick(
                        DialogActionCallback { _, audience ->
                            if (audience !is Player) return@DialogActionCallback

                            if (TeamException.handle(player) {
                                team.disband(player, true)
                            }.isError) return@DialogActionCallback

                            team.allOnlineMembers.forEach {
                                it.sendMessage(team.plugin.lang.get("disband_announcement", listOf()))
                            }
                        },
                        ClickCallback.Options.builder()
                            .uses(1)
                            .lifetime(ClickCallback.DEFAULT_LIFETIME)
                            .build()
                    ))
                    .build(),
                ActionButton.builder("<error>Cancel</error>".toComponent())
                    .tooltip("<error>Click to cancel and do nothing.</error>".toComponent())
                    .build()
            ))
        })
    }
}