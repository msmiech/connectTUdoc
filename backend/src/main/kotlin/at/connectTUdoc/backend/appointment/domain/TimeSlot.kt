package at.connectTUdoc.backend.appointment.domain

import java.time.LocalDateTime

/** A time from [begin] to [end]. The next one may begin when this one ends. */
data class TimeSlot(val begin: LocalDateTime, val end: LocalDateTime) {

    init {
        require(begin < end) { "A time slot must begin before it ends" }
    }

    /** The same rule as in the database, see V4__no_double_booking.sql and AppointmentRepository. */
    fun overlaps(other: TimeSlot): Boolean = begin < other.end && other.begin < end
}
