package org.ming.mwiter.domain.oauth.dto

import org.ming.mwiter.domain.user.dto.UserDto
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.oauth2.core.user.OAuth2User

class CustomOAuth2User(
    val userDto: UserDto
): OAuth2User {
    override fun getAttributes(): Map<String?, Any?>? {
        TODO("Not yet implemented")
    }

    override fun getAuthorities(): Collection<GrantedAuthority?>? {
        var collection: MutableCollection<GrantedAuthority> = mutableListOf()
        collection.add(object: GrantedAuthority{
            override fun getAuthority(): String? {
                return "ROLE_USER"
            }
        })

        return collection
    }

    override fun getName(): String? = userDto.name

    fun getUserId():String = userDto.userId

    fun getEmail():String = userDto.email
}