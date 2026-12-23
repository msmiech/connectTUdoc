package at.connectTUdoc.backend.config

import org.modelmapper.ModelMapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SpringConfig {

    /** Copies values between database classes and DTOs. */
    @Bean
    fun modelMapper() = ModelMapper()
}
