package at.connectTUdoc.backend.common.application

/** What the login token says about the user. The external authority may leave out name and email. */
data class CurrentUser(val uid: String, val name: String?, val email: String?)
