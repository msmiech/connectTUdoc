package at.connectTUdoc.backend.config.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.Customizer.withDefaults
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter

/** Which pages are public. Everything else needs a token. */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class WebSecurityConfig {

    @Bean
    fun publicApiPage() = WebSecurityCustomizer { web ->
        web.ignoring().requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**")
    }

    @Bean
    fun apiSecurity(httpSecurity: HttpSecurity, authenticationProvider: FirebaseAuthenticationProvider): SecurityFilterChain =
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
            .addFilterBefore(FirebaseAuthenticationTokenFilter(authenticationProvider), BasicAuthenticationFilter::class.java)
            .build()
}
