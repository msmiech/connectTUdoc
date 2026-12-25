package at.connectTUdoc.backend.chat.application

/** A file could not be stored. */
class FileStorageException @JvmOverloads constructor(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
