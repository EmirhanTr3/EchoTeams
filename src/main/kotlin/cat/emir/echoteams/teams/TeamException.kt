package cat.emir.echoteams.teams

class TeamException(val reason: Reason, message: String) : Exception(message) {

    enum class Reason {
        NOT_IN_TEAM,
        CANNOT_EXECUTE_ON_OWNER,
        CANNOT_EXECUTE_ON_ADMIN,
        CANNOT_EXECUTE_ON_MEMBER,
        CANNOT_EXECUTE_ON_ADMIN_AS_ADMIN,

        REQUIRES_OWNER,
        REQUIRES_ADMIN_OR_OWNER
    }

    companion object {
        fun notInTeam() =
            TeamException(Reason.NOT_IN_TEAM, "target is not a part of this team")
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
    }
}