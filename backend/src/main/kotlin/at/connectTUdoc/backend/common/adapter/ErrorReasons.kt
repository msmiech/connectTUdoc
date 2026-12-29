package at.connectTUdoc.backend.common.adapter

import jakarta.servlet.RequestDispatcher.ERROR_MESSAGE
import org.springframework.boot.web.error.ErrorAttributeOptions
import org.springframework.boot.webmvc.error.DefaultErrorAttributes
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestAttributes.SCOPE_REQUEST
import org.springframework.web.context.request.WebRequest

/**
 * Tells the client why a request was refused.
 * The setting of Spring Boot for this would also send the texts of unexpected errors and of records that are missing.
 */
@Component
class ErrorReasons : DefaultErrorAttributes() {

    override fun getErrorAttributes(request: WebRequest, options: ErrorAttributeOptions): MutableMap<String, Any?> {
        val answer = super.getErrorAttributes(request, options)
        val reason = request.getAttribute(ERROR_MESSAGE, SCOPE_REQUEST) as? String
        if (answer["status"] in 400..499 && !reason.isNullOrEmpty()) {
            answer["message"] = reason
        }
        return answer
    }
}
