package at.connectTUdoc.backend.common.adapter

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/** Title and version of the API page under /swagger-ui.html */
@Configuration
class OpenApiConfig {

    @Bean
    fun apiDescription(@Value("\${spring.application.version}") version: String): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("MedicalConnect")
                .description("MedicalConnect API reference for developers")
                .version(version)
        )
        .schemaRequirement("login", SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))
        .addSecurityItem(SecurityRequirement().addList("login"))
}
