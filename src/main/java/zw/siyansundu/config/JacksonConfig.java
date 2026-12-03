package zw.siyansundu.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Configuration
public class JacksonConfig {

    private static class FlexibleLocalDateDeserializer extends StdDeserializer<LocalDate> {

        private final DateTimeFormatter iso = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd
        private final DateTimeFormatter slashes = DateTimeFormatter.ofPattern("yyyy/MM/dd"); // yyyy/MM/dd

        protected FlexibleLocalDateDeserializer() {
            super(LocalDate.class);
        }

        @Override
        public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            String text = p.getText();
            if (text == null) {
                return null;
            }
            String trimmed = text.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(trimmed, iso);
            } catch (DateTimeParseException ignore) {
                // try next
            }
            try {
                return LocalDate.parse(trimmed, slashes);
            } catch (DateTimeParseException e) {
                throw ctxt.weirdStringException(trimmed, handledType(), "Expected date in yyyy-MM-dd or yyyy/MM/dd format");
            }
        }
    }

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer localDateCustomizer() {
        return builder -> builder.deserializerByType(LocalDate.class, new FlexibleLocalDateDeserializer());
    }
}









