package org.ming.mwiter.config

import org.ming.mwiter.domain.oauth.service.CustomOAuth2UserService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val customerUserService: CustomOAuth2UserService
) {
    @Bean
    fun filtetChain(http: HttpSecurity): SecurityFilterChain{
        return http.cors { it.configurationSource(corsConfigurationSource()) }
            .csrf{it.disable()}
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
            .oauth2Login{
                it.userInfoEndpoint{
                    it.userService(customerUserService)
                }
            }
            .authorizeHttpRequests {
                it.requestMatchers("/", "/api/v1/tag/test*")
                    .permitAll()
                    .anyRequest()
                    .authenticated()
            }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val conf = CorsConfiguration()
        conf.allowedOrigins = listOf("http://localhost:3000")
        conf.allowedMethods = listOf("GET", "POST", "PUT", "DELETE")
        conf.allowedHeaders = listOf("*")
        conf.allowCredentials = true

        val registry = UrlBasedCorsConfigurationSource()
        registry.registerCorsConfiguration("/**", conf)
        return registry
    }

    @Bean
    fun successHandler(): AuthenticationSuccessHandler {
        val handler = SimpleUrlAuthenticationSuccessHandler()
        val targetUri ="http://localhost:3000?login_success=true"
        handler.setDefaultTargetUrl(targetUri)
        return handler
    }
}