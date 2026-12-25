package at.connectTUdoc.backend.office.domain

/** A registration code is wrong or expired. */
class InvalidRegistrationCodeException(message: String) : Exception(message)
