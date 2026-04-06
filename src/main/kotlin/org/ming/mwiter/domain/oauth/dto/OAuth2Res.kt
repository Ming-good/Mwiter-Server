package org.ming.mwiter.domain.oauth.dto

interface OAuth2Res {
    fun getProvider():String
    fun getProviderId():String
    fun getEmail():String
    fun getName():String
}