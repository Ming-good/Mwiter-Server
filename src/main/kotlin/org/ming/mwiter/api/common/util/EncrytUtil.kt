package org.ming.mwiter.api.common.util

import com.nimbusds.jose.util.StandardCharset
import org.springframework.security.crypto.codec.Hex
import java.security.MessageDigest

object EncrytUtil {
    fun sha256(str:String):String = String(
        Hex.encode(MessageDigest.getInstance("SHA-256")
            .digest(str.toByteArray(StandardCharset.UTF_8)
            )
        )
    )
}