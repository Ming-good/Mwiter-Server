package org.ming.mwiter.api.common.filter

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.api.common.util.oauth.JWTUtil
import org.ming.mwiter.domain.oauth.dto.CustomOAuth2User
import org.ming.mwiter.domain.user.dto.UserDto
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.filter.OncePerRequestFilter

class JWTFilter(
    private val jwtUtil: JWTUtil
): OncePerRequestFilter() {
    private val log = log()

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val cookies = request.cookies
        val token = cookies.find { it.name == "Authorization" }?.value
        val isLogin = cookies.find { it.name == "isLogin" }?.value

        if (token == null || !jwtUtil.isExpired(token)) {
            filterChain.doFilter(request, response)
            return
        }

        if (isLogin != null) {
            filterChain.doFilter(request, response)
            return
        }

        val userId = jwtUtil.getUserId(token)
        val email = jwtUtil.getEmail(token)
        val name = jwtUtil.getName(token)

        // 유저 정보 객체
        val customerAuthUser = CustomOAuth2User(UserDto(userId, email, name))

        // 스프링 시큐리티 인증 토큰 생성
        val authToken = UsernamePasswordAuthenticationToken(customerAuthUser, null, customerAuthUser.authorities)

        // 세션에 사용자 등록 => 인증 완료후 세션 STATELESS상태를 위해 삭제 예정
        SecurityContextHolder.getContext().authentication = authToken
        filterChain.doFilter(request, response)
    }

}