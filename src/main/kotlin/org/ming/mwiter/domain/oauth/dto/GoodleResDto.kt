package org.ming.mwiter.domain.oauth.dto

class GoodleResDto(
    val attribute:Map<String, Any>
):OAuth2Res {
    override fun getProvider(): String {
        return "google"
    }

    override fun getProviderId(): String {
        return attribute.get("sub").toString()
    }

    override fun getEmail(): String {
        return attribute.get("email").toString()
    }

    override fun getName(): String {
        return attribute.get("name").toString()
    }
}
