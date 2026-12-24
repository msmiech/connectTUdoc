package at.connectTUdoc.backend.security

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.RSASSASigner
import com.nimbusds.jose.jwk.JWKSet
import com.nimbusds.jose.jwk.RSAKey
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import com.sun.net.httpserver.HttpServer
import org.springframework.test.context.DynamicPropertyRegistry
import java.net.InetAddress
import java.net.InetSocketAddress
import java.time.Instant
import java.util.Date

internal const val AUDIENCE = "connecttudoc-test"

/** Stands in for the external authority: publishes its public key over HTTP and signs login tokens. */
internal object TestAuthority {

    private val key = newKey()
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
    private val issuer = "http://localhost:${server.address.port}"

    init {
        publish("/.well-known/openid-configuration", """{"issuer":"$issuer","jwks_uri":"$issuer/keys","subject_types_supported":["public"]}""")
        publish("/keys", JWKSet(key.toPublicJWK()).toString())
        server.start()
    }

    fun register(settings: DynamicPropertyRegistry) =
        settings.add("spring.security.oauth2.resourceserver.jwt.issuer-uri") { issuer }

    fun newKey(): RSAKey = RSAKeyGenerator(2048).keyID("test-key").generate()

    /** @param change makes the token differ from a valid one */
    fun token(uid: String?, signedWith: RSAKey = key, change: JWTClaimsSet.Builder.() -> Unit = {}): String {
        val claims = claims(uid, change)
        val token = SignedJWT(JWSHeader.Builder(JWSAlgorithm.RS256).keyID(signedWith.keyID).build(), claims)
        token.sign(RSASSASigner(signedWith))
        return token.serialize()
    }

    fun claims(uid: String?, change: JWTClaimsSet.Builder.() -> Unit = {}): JWTClaimsSet =
        JWTClaimsSet.Builder()
            .subject(uid)
            .issuer(issuer)
            .audience(AUDIENCE)
            .issueTime(minutesFromNow(0))
            .expirationTime(minutesFromNow(5))
            .apply(change)
            .build()

    fun minutesFromNow(minutes: Long): Date = Date.from(Instant.now().plusSeconds(minutes * 60))

    private fun publish(path: String, json: String) {
        server.createContext(path) { request ->
            request.responseHeaders.add("Content-Type", "application/json")
            request.sendResponseHeaders(200, json.length.toLong())
            request.responseBody.use { it.write(json.toByteArray()) }
        }
    }
}
