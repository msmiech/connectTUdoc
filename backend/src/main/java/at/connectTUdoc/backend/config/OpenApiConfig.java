package at.connectTUdoc.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Title and version of the API page under /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiDescription(@Value("${spring.application.version}") String version) {
        return new OpenAPI().info(new Info()
                .title("MedicalConnect")
                .description("MedicalConnect API reference for developers")
                .version(version));
    }
}
