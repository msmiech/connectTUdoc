package at.connectTUdoc.backend.office.domain

import at.connectTUdoc.backend.common.domain.MedConnectConstants
import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import tools.jackson.databind.annotation.JsonDeserialize
import tools.jackson.databind.ext.javatime.deser.LocalTimeDeserializer
import java.time.LocalTime
import java.util.Objects

@Entity
class OfficeHour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    @JsonDeserialize(using = LocalTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALTIME)
    var beginTime: LocalTime? = null
    @JsonDeserialize(using = LocalTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALTIME)
    var endTime: LocalTime? = null
    @Enumerated(EnumType.STRING)
    var daytype: DayType? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OfficeHour
        return id == other.id &&
                beginTime == other.beginTime &&
                endTime == other.endTime &&
                daytype == other.daytype
    }

    override fun hashCode(): Int = Objects.hash(id, beginTime, endTime, daytype)
}
