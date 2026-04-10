package org.ming.mwiter.api.common.util.oauth

import com.nimbusds.jose.util.StandardCharset
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.ming.mwiter.api.common.util.oauth.JwtClaims.EMAIL
import org.ming.mwiter.api.common.util.oauth.JwtClaims.USER_ID
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant.now
import java.util.Date
import javax.crypto.SecretKey

object JwtClaims {
    val USER_ID = "userId"
    val EMAIL = "email"
}

@Component
class JWTUtil(
    @Value("\${jwt.secret}")
    val secret:String
) {
    private val secretKey: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray(StandardCharset.UTF_8))
    private val expirationTm = Duration.ofMinutes(10)
    fun createJwt(userId:String, email:String):String = Jwts.builder()
        .claims(
            mapOf(
                USER_ID to userId,
                EMAIL to email
            )
        )
        .issuedAt(Date.from(now()))
        .expiration(Date.from(now().plus(expirationTm)))
        .signWith(secretKey)
        .compact()

    fun getUserId(token:String):String = Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .payload
        .get(USER_ID, String::class.java)


    fun getEmail(token:String):String = Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .payload
        .get(EMAIL, String::class.java)

    fun isExpired(token:String):Boolean = Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .payload
        .expiration
        .before(Date.from(now()))
}