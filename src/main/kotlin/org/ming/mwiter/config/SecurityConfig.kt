package org.ming.mwiter.config

import org.ming.mwiter.api.common.filter.JWTFilter
import org.ming.mwiter.api.common.util.oauth.CustomSuccessHandler
import org.ming.mwiter.api.common.util.oauth.JWTUtil
import org.ming.mwiter.domain.oauth.service.CustomOAuth2UserService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val customerUserService: CustomOAuth2UserService,
    private val customerSuccessHandler: CustomSuccessHandler,
    private val jwtUtil: JWTUtil
) {
    @Bean
    fun filtetChain(http: HttpSecurity): SecurityFilterChain{
        return http.cors { it.configurationSource(corsConfigurationSource()) }
            .csrf{it.disable()}
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
            .addFilterBefore(JWTFilter(jwtUtil), UsernamePasswordAuthenticationFilter::class.java)
            .oauth2Login{
                it.userInfoEndpoint{
                    it.userService(customerUserService)
                }.successHandler(customerSuccessHandler)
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
}