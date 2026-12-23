package at.connectTUdoc.backend.config.security

import at.connectTUdoc.backend.service.FirebaseService
import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component

/** Asks Firebase who the token belongs to. */
@Component
class FirebaseAuthenticationProvider(private val firebaseService: FirebaseService) : AuthenticationProvider {

    override fun supports(authentication: Class<*>): Boolean =
        FirebaseAuthenticationToken::class.java.isAssignableFrom(authentication)

    override fun authenticate(authentication: Authentication): Authentication? {
        if (!supports(authentication.javaClass)) {
            return null
        }
        val uid = firebaseService.getUserIdFromIdToken(authentication.credentials.toString())
        return FirebaseAuthenticationToken(uid, authentication.credentials, authenticated = true)
    }
}
