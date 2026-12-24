package at.connectTUdoc.backend.model

import at.connectTUdoc.backend.exception.InvalidRegistrationCodeException
import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant

private const val MAX_ATTEMPTS = 5
private val VALIDITY = Duration.ofMinutes(5)
private val random = SecureRandom()

/**
 * SEC-06: patients show this code to the staff to prove that they are there.
 * It is short-lived and useless after a few attempts, so eight digits are enough and it can still be typed.
 */
@Entity
class RegistrationCode() {
    @Id
    var patientId: Long? = null
    var code: Int = 0
    var expires: Instant = Instant.EPOCH
    var attempts: Int = 0

    constructor(patientId: Long, now: Instant) : this() {
        this.patientId = patientId
        code = random.nextInt(10_000_000, 100_000_000)
        expires = now + VALIDITY
    }

    /** Counts as an attempt, so the caller has to save this object even if the code is wrong. */
    fun check(given: Int?, now: Instant) {
        if (now > expires) {
            throw InvalidRegistrationCodeException("Der Code ist bereits abgelaufen. Bitte erzeugen Sie einen neuen Code.")
        }
        if (attempts >= MAX_ATTEMPTS) {
            throw InvalidRegistrationCodeException("Zu viele falsche Versuche. Bitte erzeugen Sie einen neuen Code.")
        }
        attempts++
        if (given != code) {
            throw InvalidRegistrationCodeException("Der Code ist invalid. Bitte versuchen Sie es erneut.")
        }
    }
}
