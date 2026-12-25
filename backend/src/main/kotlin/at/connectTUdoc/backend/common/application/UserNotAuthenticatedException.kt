package at.connectTUdoc.backend.common.application

import org.springframework.http.HttpStatus
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.annotation.ResponseStatus

/** The token or the user is not accepted. */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
class UserNotAuthenticatedException(message: String) : AuthenticationException(message)
