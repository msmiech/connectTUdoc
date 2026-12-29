package at.connectTUdoc.backend.common.application

/** The user is logged in, but does not work at an office. */
class UserNotAuthenticatedException(message: String) : RuntimeException(message)
