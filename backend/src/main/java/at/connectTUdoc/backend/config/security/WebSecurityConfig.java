package at.connectTUdoc.backend.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * This class implements the settings for the spring WebSecurity
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Bean
    public WebSecurityCustomizer publicApiPage() {
        return web -> web.ignoring().requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**");
    }

    @Bean
    public SecurityFilterChain apiSecurity(HttpSecurity httpSecurity, FirebaseAuthenticationProvider authenticationProvider) throws Exception {
        return httpSecurity
            .cors(withDefaults())
            .csrf(AbstractHttpConfigurer::disable) // no cookies: the token comes in a header
            .authorizeHttpRequests(requests -> requests
                .requestMatchers(HttpMethod.GET,
                    "/office",
                    "/office/{id}",
                    "/office/searchText/{searchText}",
                    "/office/searchTextNameOnly/{searchText}",
                    "/office/searchTextSpecialityNameOnly/{searchText}",
                    "/office/searchTextDoctorNameOnly/{searchText}",
                    "/appointment/available/{officeId}/{date}").permitAll()
                .anyRequest().authenticated())
            .redirectToHttps(withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(new FirebaseAuthenticationTokenFilter(authenticationProvider), BasicAuthenticationFilter.class)
            .build();
    }
}
