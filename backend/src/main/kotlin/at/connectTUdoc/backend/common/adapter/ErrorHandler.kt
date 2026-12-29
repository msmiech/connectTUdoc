package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.common.application.UserNotAuthenticatedException
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.NestedExceptionUtils.getMostSpecificCause
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.sql.SQLException

/** SQL standard, class 22: the data does not fit, for example because a text is too long. */
private const val DATA_EXCEPTION = "22"

/** Which HTTP status belongs to which error. */
@RestControllerAdvice
class ErrorHandler {

    @ExceptionHandler(ResourceNotFoundException::class)
    fun notFound(response: HttpServletResponse) = response.sendError(HttpStatus.NOT_FOUND.value())

    @ExceptionHandler(UserNotAuthenticatedException::class)
    fun notAuthenticated(response: HttpServletResponse) = response.sendError(HttpStatus.UNAUTHORIZED.value())

    /** Only the database knows some limits. If a request breaks them, the caller has to change the request. */
    @ExceptionHandler
    fun invalidData(e: DataIntegrityViolationException, response: HttpServletResponse) {
        val state = (getMostSpecificCause(e) as? SQLException)?.sqlState.orEmpty()
        if (!state.startsWith(DATA_EXCEPTION)) {
            throw e // something else is wrong
        }
        response.sendError(HttpStatus.BAD_REQUEST.value(), "Ein Text ist zu lang oder enthält ungültige Zeichen.")
    }
}
