package at.connectTUdoc.backend.config.security;

import com.google.api.client.util.Strings;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Checks the Firebase token of a request before anything else sees the request
 */
public class FirebaseAuthenticationTokenFilter extends OncePerRequestFilter {

    private static final String TOKEN_HEADER = "X-Firebase-Auth";

    private final AuthenticationProvider authenticationProvider;
    private final AuthenticationEntryPoint refusal = new Http403ForbiddenEntryPoint();

    public FirebaseAuthenticationTokenFilter(AuthenticationProvider authenticationProvider) {
        this.authenticationProvider = authenticationProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        final String authToken = request.getHeader(TOKEN_HEADER);

        if (Strings.isNullOrEmpty(authToken)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            Authentication auth = authenticationProvider.authenticate(new FirebaseAuthenticationToken(null, authToken));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
        } catch (AuthenticationException e) {
            refusal.commence(request, response, e);
            return;
        }

        chain.doFilter(request, response);
    }
}
