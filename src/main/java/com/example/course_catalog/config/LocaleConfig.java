package com.example.course_catalog.config;

import com.example.course_catalog.i18n.LangParamLocaleResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Multi-language support.
 * Texts live in src/main/resources/messages*.properties:
 *   messages.properties     -> Georgian (primary language and the fallback for everything)
 *   messages_en.properties  -> English
 * Spring Boot creates the MessageSource from the spring.messages.* properties.
 */
@Configuration
public class LocaleConfig {

    public static final Locale GEORGIAN = Locale.forLanguageTag("ka");
    public static final List<Locale> SUPPORTED_LOCALES = List.of(GEORGIAN, Locale.ENGLISH);

    // The bean MUST be named "localeResolver" for Spring MVC to use it
    @Bean
    public LocaleResolver localeResolver() {
        LangParamLocaleResolver resolver = new LangParamLocaleResolver();
        resolver.setSupportedLocales(SUPPORTED_LOCALES);
        resolver.setDefaultLocale(GEORGIAN);
        return resolver;
    }
}
