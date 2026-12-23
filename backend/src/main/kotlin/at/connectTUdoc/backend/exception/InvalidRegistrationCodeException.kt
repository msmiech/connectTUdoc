package at.connectTUdoc.backend.exception

/** A registration code is wrong or expired. */
class InvalidRegistrationCodeException(message: String) : Exception(message)
