package at.connectTUdoc.backend.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

/**
 * This class implements the settings for the spring WebSecurity
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    @Bean
    public WebSecurityCustomizer publicApiPage() {
        return web -> web.ignoring().antMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**");
    }

    @Bean
    public SecurityFilterChain apiSecurity(HttpSecurity httpSecurity, FirebaseAuthenticationProvider authenticationProvider) throws Exception {
        return httpSecurity
            .cors().and()
            .csrf().disable()
            .authorizeRequests()
            .antMatchers(HttpMethod.GET, "/office").permitAll()
            .antMatchers(HttpMethod.GET, "/office/{id}").permitAll()
            .antMatchers(HttpMethod.GET, "/office/searchText/{searchText}").permitAll()
            .antMatchers(HttpMethod.GET, "/office/searchTextNameOnly/{searchText}").permitAll()
            .antMatchers(HttpMethod.GET, "/office/searchTextSpecialityNameOnly/{searchText}").permitAll()
            .antMatchers(HttpMethod.GET, "/office/searchTextDoctorNameOnly/{searchText}").permitAll()
            .antMatchers(HttpMethod.GET, "/appointment/available/{officeId}/{date}").permitAll()
            .anyRequest().authenticated()
            .and().requiresChannel().anyRequest().requiresSecure()
            .and().sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and().addFilterBefore(new FirebaseAuthenticationTokenFilter(authenticationProvider), BasicAuthenticationFilter.class)
            .build();
    }
}
