package org.ming.mwiter.domain.oauth.service

import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.domain.oauth.dto.AuthUserDto
import org.ming.mwiter.domain.oauth.dto.CustomOAuth2User
import org.ming.mwiter.domain.oauth.dto.GoodleResDto
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service

@Service
class CustomOAuth2UserService: DefaultOAuth2UserService() {
    private val log = log()
    override fun loadUser(userReq: OAuth2UserRequest): OAuth2User? {
        val oauth2User = super.loadUser(userReq)
        log.info { oauth2User }

        val registrationId = userReq.clientRegistration.registrationId
        var oauthRes: GoodleResDto? = null
        if (registrationId.equals("google")) {
            oauthRes = GoodleResDto(oauth2User.attributes)
        }else {
            return null
        }

        var userName = "${oauthRes.getProvider()} ${oauthRes.getProviderId()}"
        val authUserDto = AuthUserDto(userId = userName, name = oauthRes.getName())
        return CustomOAuth2User(authUserDto)
    }
}