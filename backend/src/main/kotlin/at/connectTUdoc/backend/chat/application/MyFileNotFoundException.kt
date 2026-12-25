package at.connectTUdoc.backend.chat.application

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

/** A file to download does not exist. */
@ResponseStatus(HttpStatus.NOT_FOUND)
class MyFileNotFoundException @JvmOverloads constructor(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
