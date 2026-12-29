package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.BackendApplication
import at.connectTUdoc.backend.security.TestAuthority
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpRequest.BodyPublishers
import java.net.http.HttpResponse
import java.net.http.HttpResponse.BodyHandlers

private const val SECRET = "/srv/attachments/7 cannot be written"

/**
 * FR-09: a refused request says why, in German. Other errors reveal nothing.
 * Only a real server creates the answers to errors, so MockMvc cannot test them.
 */
@SpringBootTest(
    classes = [BackendApplication::class],
    webEnvironment = RANDOM_PORT,
    properties = ["server.forward-headers-strategy=framework"] // so that the test can do without a certificate
)
@Import(ErrorAnswerTest.BrokenController::class)
class ErrorAnswerTest {

    @Value("\${local.server.port}")
    private var port = 0

    @Test
    fun refusedRequest_saysWhy() {
        val answer = send("/appointment", """{"office":{"id":1},"appointmentBegin":"2019-01-07 10:00","appointmentEnd":"2019-01-07 10:30"}""")

        assertEquals(400, answer.statusCode())
        assertEquals("Termin muss in der Zukunft sein.", message(answer))
    }

    @Test
    fun chatOfOthers_looksLikeAMissingChat() {
        val ofOthers = send("/chat/thread/1", user = "test-patient-02")
        val missing = send("/chat/thread/999", user = "test-patient-02")

        assertEquals(404, ofOthers.statusCode())
        assertEquals(withoutTimeAndPath(missing), withoutTimeAndPath(ofOthers))
    }

    @Test
    fun unexpectedError_revealsNothing() = assertRevealsNothing("/broken/unexpected")

    @Test
    fun failureOfTheBackend_revealsNothing() = assertRevealsNothing("/broken/known")

    private fun assertRevealsNothing(path: String) {
        val answer = send(path)

        assertEquals(500, answer.statusCode())
        assertFalse(SECRET in answer.body(), answer.body())
    }

    private fun send(path: String, body: String? = null, user: String = "test-patient-01"): HttpResponse<String> {
        val request = HttpRequest.newBuilder(URI("http://localhost:$port$path"))
            .header("X-Forwarded-Proto", "https")
            .header("Authorization", "Bearer " + TestAuthority.token(user))
            .header("Content-Type", "application/json")
        body?.let { request.POST(BodyPublishers.ofString(it)) }
        return HttpClient.newHttpClient().use { it.send(request.build(), BodyHandlers.ofString()) }
    }

    private fun message(answer: HttpResponse<String>) = Regex(""""message":"([^"]*)"""").find(answer.body())?.groupValues?.get(1)

    private fun withoutTimeAndPath(answer: HttpResponse<String>) =
        answer.body().replace(Regex(""""(timestamp|path)":"[^"]*""""), "")

    @RestController
    class BrokenController {

        @GetMapping("/broken/unexpected")
        fun unexpected(): Nothing = throw IllegalStateException(SECRET)

        @GetMapping("/broken/known")
        fun known(): Nothing = throw ResponseStatusException(INTERNAL_SERVER_ERROR, SECRET)
    }

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun useTestAuthority(settings: DynamicPropertyRegistry) = TestAuthority.register(settings)
    }
}
