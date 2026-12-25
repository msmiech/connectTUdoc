package at.connectTUdoc.backend.config.security

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.Customizer.withDefaults
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.core.OAuth2TokenValidator
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtClaimNames
import org.springframework.security.oauth2.jwt.JwtClaimValidator
import org.springframework.security.oauth2.jwt.JwtTimestampValidator
import org.springframework.security.web.SecurityFilterChain

/**
 * Which pages are public. Everything else needs a login token of the external authority (SEC-01).
 * Spring Boot sets up the check of signature, issuer, audience and time from the settings under "Login".
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class WebSecurityConfig {

    @Bean
    fun publicApiPage() = WebSecurityCustomizer { web ->
        web.ignoring().requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**")
    }

    /** Spring would accept a token without a user or an end, and would not check the audience if the setting is empty. */
    @Bean
    fun additionalTokenChecks(
        @Value("\${spring.security.oauth2.resourceserver.jwt.audiences}") audience: String
    ): OAuth2TokenValidator<Jwt> {
        require(audience.isNotBlank()) { "The setting for the audience of login tokens is empty" }
        return DelegatingOAuth2TokenValidator(
            JwtClaimValidator<String>(JwtClaimNames.SUB) { !it.isNullOrBlank() },
            JwtTimestampValidator().apply { setAllowEmptyExpiryClaim(false) }
        )
    }

    @Bean
    fun apiSecurity(httpSecurity: HttpSecurity): SecurityFilterChain =
        httpSecurity
            .cors(withDefaults())
            .csrf { it.disable() } // no cookies: the token comes in a header
            .authorizeHttpRequests {
                it.requestMatchers(
                    HttpMethod.GET,
                    "/office",
                    "/office/{id}",
                    "/office/searchText/{searchText}",
                    "/office/searchTextNameOnly/{searchText}",
                    "/office/searchTextSpecialityNameOnly/{searchText}",
                    "/office/searchTextDoctorNameOnly/{searchText}",
                    "/appointment/available/{officeId}/{date}"
                ).permitAll()
                    .anyRequest().authenticated()
            }
            .redirectToHttps(withDefaults())
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .oauth2ResourceServer { it.jwt(withDefaults()) }
            .build()
}
