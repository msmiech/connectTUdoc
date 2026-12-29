package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.common.application.CurrentUser
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt

fun currentUser(): CurrentUser {
    val token = SecurityContextHolder.getContext().authentication!!.principal as Jwt
    return CurrentUser(token.subject!!, token.getClaimAsString("name"), token.getClaimAsString("email"))
}

/** The ID that the external authority gives the user who is logged in. */
fun currentUid(): String = SecurityContextHolder.getContext().authentication!!.name
