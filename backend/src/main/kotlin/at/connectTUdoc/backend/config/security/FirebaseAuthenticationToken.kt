package at.connectTUdoc.backend.config.security

import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.core.authority.AuthorityUtils

/** The token of a request and, once Firebase has accepted it, the ID of its user. */
class FirebaseAuthenticationToken(
    private val principal: Any?,
    private val credentials: Any?,
    authenticated: Boolean
) : AbstractAuthenticationToken(AuthorityUtils.NO_AUTHORITIES) {

    init {
        isAuthenticated = authenticated
    }

    override fun getCredentials(): Any? = credentials

    override fun getPrincipal(): Any? = principal
}
