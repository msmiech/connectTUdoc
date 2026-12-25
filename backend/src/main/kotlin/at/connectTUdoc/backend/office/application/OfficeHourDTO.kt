package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.common.domain.MedConnectConstants
import at.connectTUdoc.backend.office.domain.DayType
import com.fasterxml.jackson.annotation.JsonFormat
import tools.jackson.databind.annotation.JsonDeserialize
import tools.jackson.databind.ext.javatime.deser.LocalTimeDeserializer
import java.time.LocalTime
import java.util.Objects

class OfficeHourDTO {
    var id: Long? = null
    @JsonDeserialize(using = LocalTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALTIME)
    var beginTime: LocalTime? = null
    @JsonDeserialize(using = LocalTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALTIME)
    var endTime: LocalTime? = null
    var daytype: DayType? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OfficeHourDTO
        return id == other.id &&
                beginTime == other.beginTime &&
                endTime == other.endTime &&
                daytype == other.daytype
    }

    override fun hashCode(): Int = Objects.hash(id, beginTime, endTime, daytype)

    override fun toString(): String = "ID: $id\nB-Time:$beginTime\nE-Time:$endTime\nDayType: $daytype"
}
