package org.ming.mwiter.api.common.util.oauth

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.ming.mwiter.domain.oauth.dto.CustomOAuth2User
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.stereotype.Component

@Component
class CustomSuccessHandler(
    private val jwtUtil: JWTUtil
): SimpleUrlAuthenticationSuccessHandler() {
    override fun onAuthenticationSuccess(
        request: HttpServletRequest?,
        response: HttpServletResponse?,
        authentication: Authentication?
    ) {
        val principal = authentication?.principal as CustomOAuth2User

        val userId = principal.getUserId()
        val email = principal.getEmail()
        val name = principal.name

        val token = jwtUtil.createJwt(userId = userId, email = email, name=name)
        response?.addCookie(createCookie("Authorization", token))
        response?.addCookie(createCookie("isLogin", jwtUtil.getUserId(token), isHttpOnly = false))
        response?.sendRedirect("http://localhost:3000?login_success=true")
    }

    private fun createCookie(key:String,value:String, isHttpOnly: Boolean = true): Cookie {
        val cookie = Cookie(key, value)
        cookie.maxAge = 60 * 10
        cookie.path="/"
        cookie.isHttpOnly = isHttpOnly
        return cookie
    }
}