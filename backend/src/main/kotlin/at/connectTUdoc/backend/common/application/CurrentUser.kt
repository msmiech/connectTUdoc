package at.connectTUdoc.backend.common.application

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt

/** What the login token says about the user. The external authority may leave out name and email. */
data class CurrentUser(val uid: String, val name: String?, val email: String?)

fun currentUser(): CurrentUser {
    val token = SecurityContextHolder.getContext().authentication!!.principal as Jwt
    return CurrentUser(token.subject!!, token.getClaimAsString("name"), token.getClaimAsString("email"))
}

/** The ID that the external authority gives the user who is logged in. */
fun currentUid(): String = SecurityContextHolder.getContext().authentication!!.name
