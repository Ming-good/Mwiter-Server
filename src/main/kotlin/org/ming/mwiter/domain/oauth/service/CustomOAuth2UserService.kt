package org.ming.mwiter.domain.oauth.service

import org.ming.mwiter.api.common.util.EncrytUtil
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.domain.oauth.dto.CustomOAuth2User
import org.ming.mwiter.domain.oauth.dto.GoodleResDto
import org.ming.mwiter.domain.user.service.UserService
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service

@Service
class CustomOAuth2UserService(
    private val userService: UserService
): DefaultOAuth2UserService() {
    private val log = log()
    override fun loadUser(userReq: OAuth2UserRequest): OAuth2User? {
        val oauth2User = super.loadUser(userReq)
        log.info { oauth2User }

//        val registrationId = userReq.clientRegistration.registrationId
        var oauthRes = GoodleResDto(oauth2User.attributes)
        var userId = EncrytUtil.sha256("${oauthRes.getProvider()}:${oauthRes.getProviderId()}")
        var name = oauthRes.getName()
        var email = oauthRes.getEmail()
        val user = userService.userOAuthJoin(userId, name, email)

        return CustomOAuth2User(user)
    }
}