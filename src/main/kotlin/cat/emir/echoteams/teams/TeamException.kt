package cat.emir.echoteams.teams

import cat.emir.echolib.theme.ThemeManager
import cat.emir.echoteams.EchoTeams
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.command.CommandSender

class TeamException(val reason: Reason, message: String) : Exception(message) {

    enum class Reason {
        NOT_IN_TEAM,
        ALREADY_IN_A_TEAM,
        CANNOT_EXECUTE_ON_OWNER,
        CANNOT_EXECUTE_ON_ADMIN,
        CANNOT_EXECUTE_ON_MEMBER,
        CANNOT_EXECUTE_ON_ADMIN_AS_ADMIN,

        REQUIRES_OWNER,
        REQUIRES_ADMIN_OR_OWNER,

        NAME_ALREADY_EXISTS,

        CREATE_TOO_SHORT,
        CREATE_TOO_LONG,
        CREATE_INVALID_CHARACTERS,

        LEAVE_CANNOT_OWNER,

        INVITE_ALREADY_INVITED,
        INVITE_NOT_INVITED,
        INVITE_TEAM_FULL,

        ALLY_ALREADY_ALLIED,
        ALLY_ALREADY_REQUESTED,
        ALLY_NOT_ALLIED,
        ALLY_CANNOT_SELF
    }

    class HandleResult<T>(val status: Status, val data: T?) {
        enum class Status {
            SUCCESS, ERROR
        }

        val isSuccessful: Boolean
            get() = status == Status.SUCCESS

        val isError: Boolean
            get() = status == Status.ERROR
    }

    companion object {
        inline fun <T> handle(sender: CommandSender, function: () -> T): HandleResult<T> {
            return handle(sender, emptyList(), function)
        }

        inline fun <T> handle(
            sender: CommandSender,
            data: List<Pair<String, String>>,
            function: () -> T
        ): HandleResult<T> {
            try {
                return HandleResult(HandleResult.Status.SUCCESS, function())
            } catch (error: TeamException) {
                val message = EchoTeams.instance.lang.getOrNull("errors.${error.reason.name.lowercase()}")
                    ?: error.message
                    ?: "<fatal>Missing message for error ${error.reason.name}.</fatal>"

                val resolvers = mutableListOf(ThemeManager.instance.createTagResolver())

                for (pair in data) {
                    resolvers.add(Placeholder.unparsed(pair.first, pair.second))
                }

                sender.sendRichMessage(message, TagResolver.resolver(resolvers))
                return HandleResult(HandleResult.Status.ERROR, null)
            }
        }

        fun notInTeam() =
            TeamException(Reason.NOT_IN_TEAM, "target is not a part of this team")
        fun alreadyInATeam() =
            TeamException(Reason.ALREADY_IN_A_TEAM, "target is already in a team")
        fun cannotExecuteOnOwner() =
            TeamException(Reason.CANNOT_EXECUTE_ON_OWNER, "cannot execute this action on target as they are the owner of this team")
        fun cannotExecuteOnAdmin() =
            TeamException(Reason.CANNOT_EXECUTE_ON_ADMIN, "cannot execute this action on target as they are an admin of this team")
        fun cannotExecuteOnMember() =
            TeamException(Reason.CANNOT_EXECUTE_ON_MEMBER, "cannot execute this action on target as they are a member of this team")
        fun cannotExecuteOnAdminAsAdmin() =
            TeamException(Reason.CANNOT_EXECUTE_ON_ADMIN_AS_ADMIN, "cannot execute this action on target as they are also an admin")

        fun requiresOwner() = TeamException(Reason.REQUIRES_OWNER, "this action requires the owner of this team")
        fun requiresAdminOrOwner() = TeamException(Reason.REQUIRES_ADMIN_OR_OWNER, "this action requires the owner or an admin of this team")

        fun nameAlreadyExists() = TeamException(Reason.NAME_ALREADY_EXISTS, "a team with this name already exists")
    }

    class Create {
        companion object {
            fun tooShort() = TeamException(Reason.CREATE_TOO_SHORT, "team name too short")
            fun tooLong() = TeamException(Reason.CREATE_TOO_LONG, "team name too long")
            fun invalidCharacters() = TeamException(Reason.CREATE_INVALID_CHARACTERS, "team name contains invalid characters")
        }
    }

    class Leave {
        companion object {
            fun cannotLeaveAsOwner() = TeamException(Reason.LEAVE_CANNOT_OWNER, "owner of the team cannot leave the team")
        }
    }

    class Invite {
        companion object {
            fun alreadyInvited() = TeamException(Reason.INVITE_ALREADY_INVITED, "target is already invited")
            fun notInvited() = TeamException(Reason.INVITE_NOT_INVITED, "target is not invited")
            fun teamFull() = TeamException(Reason.INVITE_TEAM_FULL, "target team is full")
        }
    }

    class Ally {
        companion object {
            fun alreadyAllied() = TeamException(Reason.ALLY_ALREADY_ALLIED, "targets are already allied")
            fun alreadyRequested() = TeamException(Reason.ALLY_ALREADY_REQUESTED, "already sent ally request to target")
            fun notAllied() = TeamException(Reason.ALLY_NOT_ALLIED, "targets are not allied")
            fun cannotAllySelf() = TeamException(Reason.ALLY_CANNOT_SELF, "targets cannot be same")
        }
    }
}