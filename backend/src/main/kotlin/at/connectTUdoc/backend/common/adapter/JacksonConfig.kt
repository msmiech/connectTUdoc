package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.common.domain.MedConnectConstants
import com.fasterxml.jackson.annotation.Nulls
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JacksonModule
import tools.jackson.databind.ValueDeserializer
import tools.jackson.databind.introspect.DefaultAccessorNamingStrategy
import tools.jackson.databind.module.SimpleModule
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** How the API reads and writes JSON. */
@Configuration
class JacksonConfig {

    /** Without this, the answers lose the eMail field: Jackson 3 ignores getters such as geteMail. */
    @Bean
    fun lowerCaseGetters() = JsonMapperBuilderCustomizer { builder ->
        builder.accessorNaming(DefaultAccessorNamingStrategy.Provider().withFirstCharAcceptance(true, false))
    }

    /** Refuses lists such as [null], because the code expects real entries. */
    @Bean
    fun noNullInLists() = JsonMapperBuilderCustomizer { builder ->
        builder.changeDefaultNullHandling { it.withContentNulls(Nulls.FAIL) }
    }

    @Bean
    fun jsonMapperJava8DateTimeModule(): JacksonModule = SimpleModule()
        .addDeserializer(LocalDate::class.java, fromText(MedConnectConstants.JSON_FORMAT_DATETIME, LocalDate::parse))
        .addDeserializer(LocalTime::class.java, fromText(MedConnectConstants.JSON_FORMAT_LOCALTIME, LocalTime::parse))
        .addDeserializer(LocalDateTime::class.java, fromText(MedConnectConstants.JSON_FORMAT_LOCALDATETIME, LocalDateTime::parse))

    private fun <T : Any> fromText(pattern: String, parse: (String, DateTimeFormatter) -> T) = object : ValueDeserializer<T>() {
        private val format = DateTimeFormatter.ofPattern(pattern)

        override fun deserialize(parser: JsonParser, context: DeserializationContext): T = parse(parser.valueAsString, format)
    }
}
