package cat.emir.echoteams.dialogs

import cat.emir.echolib.extensions.toComponent
import cat.emir.echoteams.arguments.nameOrUniqueId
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
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

@Suppress("UnstableApiUsage")
class TransferDialog(val team: Team, val newOwner: OfflinePlayer) {

    fun open(player: Player) {
        player.showDialog(Dialog.create { dialog -> dialog.empty()
            .base(DialogBase.builder("<error>Confirm Team Ownership Transfer</error>".toComponent())
                .body(listOf(
                    DialogBody.plainMessage("<primary>By clicking on <success>Confirm</success> you will transfer the ownership of your team <secondary>${team.name}</secondary> to <secondary>${newOwner.name}</secondary>.</primary>".toComponent(), 450),
                    DialogBody.plainMessage("<primary>This decision is <u><secondary>final</secondary></u> and cannot be reversed.</primary>".toComponent(), 400)
                ))
                .build()
            )
            .type(DialogType.confirmation(
                ActionButton.builder("<success>Confirm</success>".toComponent())
                    .tooltip("<success>Click to transfer ownership.</success>".toComponent())
                    .action(DialogAction.customClick(
                        DialogActionCallback { _, audience ->
                            if (audience !is Player) return@DialogActionCallback

                            if (TeamException.handle(player) {
                                team.transferOwnership(player, newOwner, true)
                            }.isError) return@DialogActionCallback

                            team.allOnlineMembers.forEach {
                                it.sendMessage(team.plugin.lang.get("transfer_announcement", listOf("new_owner" to newOwner.nameOrUniqueId)))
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