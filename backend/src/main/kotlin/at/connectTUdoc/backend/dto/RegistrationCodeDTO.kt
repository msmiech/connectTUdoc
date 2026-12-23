package at.connectTUdoc.backend.dto

import com.fasterxml.jackson.annotation.JsonIgnore
import java.security.SecureRandom
import java.time.LocalDateTime
import java.util.Objects

class RegistrationCodeDTO {
    @JsonIgnore
    var expire: LocalDateTime? = LocalDateTime.now().plusMinutes(5)
    var code: Int? = SecureRandom().nextInt(1000, 10000)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as RegistrationCodeDTO
        return expire == other.expire &&
                code == other.code
    }

    override fun hashCode(): Int = Objects.hash(expire, code)
}
