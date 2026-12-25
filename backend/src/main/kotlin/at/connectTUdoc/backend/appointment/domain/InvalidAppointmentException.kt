package at.connectTUdoc.backend.appointment.domain

/** An appointment breaks a booking rule. */
class InvalidAppointmentException(message: String) : Exception(message)
