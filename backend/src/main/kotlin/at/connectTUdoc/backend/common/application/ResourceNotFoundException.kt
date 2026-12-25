package at.connectTUdoc.backend.common.application

/** A record does not exist. */
open class ResourceNotFoundException(message: String) : RuntimeException(message)
