package at.connectTUdoc.backend.security

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors

/** QR-07: an app often sends several requests at once when a user logs in for the first time. */
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DirtiesContext
class FirstVisitTest : AbstractAccessTest() {

    @Test
    fun parallelRequestsOfANewUser_allSucceed() {
        for (user in (1..5).map { "first-visit-$it" }) {
            val start = CyclicBarrier(8)
            val answers = Executors.newFixedThreadPool(8).use { threads ->
                (1..8).map { threads.submit(Callable { start.await(); call(user, get("$HOST/patient/current")) }) }.map { it.get() }
            }
            assertEquals(List(8) { 200 }, answers.map { it.status })
            assertEquals(1, answers.map { it.contentAsString }.distinct().size, "All answers are about the same patient")
        }
    }
}
