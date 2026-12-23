package at.connectTUdoc.backend.config;


import at.connectTUdoc.backend.helper.MedConnectConstants;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.introspect.DefaultAccessorNamingStrategy;
import tools.jackson.databind.module.SimpleModule;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * This class contains the advanced configuration for the util Jackson, which is general used at the RESTful endpoints for JSON-conversation.
 */
@Configuration
public class JacksonConfig {
    /** Without this, the answers lose the eMail field: Jackson 3 ignores getters such as geteMail. */
    @Bean
    public JsonMapperBuilderCustomizer lowerCaseGetters() {
        return builder -> builder.accessorNaming(
                new DefaultAccessorNamingStrategy.Provider().withFirstCharAcceptance(true, false));
    }

    @Bean
    public JacksonModule jsonMapperJava8DateTimeModule() {
        SimpleModule module = new SimpleModule();
        module.addDeserializer(LocalDate.class, new ValueDeserializer<>() {
            @Override
            public LocalDate deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
                return LocalDate.parse(jsonParser.getValueAsString(), DateTimeFormatter.ofPattern(MedConnectConstants.JSON_FORMAT_DATETIME));
            }
        });
        module.addDeserializer(LocalTime.class, new ValueDeserializer<>() {
            @Override
            public LocalTime deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
                return LocalTime.parse(jsonParser.getValueAsString(), DateTimeFormatter.ofPattern(MedConnectConstants.JSON_FORMAT_LOCALTIME));
            }
        });
        module.addDeserializer(LocalDateTime.class, new ValueDeserializer<>() {
            @Override
            public LocalDateTime deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
                return LocalDateTime.parse(jsonParser.getValueAsString(), DateTimeFormatter.ofPattern(MedConnectConstants.JSON_FORMAT_LOCALDATETIME));
            }
        });
        return module;
    }
}
