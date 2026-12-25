package at.connectTUdoc.backend.common.application

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

/** A record does not exist. */
@ResponseStatus(HttpStatus.NOT_FOUND)
class ResourceNotFoundException @JvmOverloads constructor(message: String = "Resource not found!") : RuntimeException(message)
