package at.connectTUdoc.backend.config.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint
import org.springframework.web.filter.OncePerRequestFilter

private const val TOKEN_HEADER = "X-Firebase-Auth"

/** Checks the Firebase token of a request before anything else sees the request. */
class FirebaseAuthenticationTokenFilter(private val authenticationProvider: AuthenticationProvider) : OncePerRequestFilter() {

    private val refusal = Http403ForbiddenEntryPoint()

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val token = request.getHeader(TOKEN_HEADER)
        if (token.isNullOrEmpty()) {
            chain.doFilter(request, response)
            return
        }
        try {
            val context = SecurityContextHolder.createEmptyContext()
            context.authentication = authenticationProvider.authenticate(
                FirebaseAuthenticationToken(principal = null, credentials = token, authenticated = false)
            )
            SecurityContextHolder.setContext(context)
        } catch (e: AuthenticationException) {
            refusal.commence(request, response, e)
            return
        }
        chain.doFilter(request, response)
    }
}
