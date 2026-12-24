package com.example.course_catalog.i18n;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Locale;

/**
 * Decides the language of each request:
 *  1. ?lang=en / ?lang=ka in the URL (handy in a browser)
 *  2. otherwise the standard Accept-Language header (e.g. "en-US,en;q=0.9")
 *  3. otherwise / unsupported language -> the default locale (Georgian)
 * Nothing is stored in a session or cookie, which suits a stateless REST API.
 */
public class LangParamLocaleResolver extends AcceptHeaderLocaleResolver {

    public static final String LANG_PARAM = "lang";

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String lang = request.getParameter(LANG_PARAM);
        if (StringUtils.hasText(lang)) {
            Locale requested = Locale.forLanguageTag(lang.trim());
            for (Locale supported : getSupportedLocales()) {
                if (supported.getLanguage().equals(requested.getLanguage())) {
                    return supported;
                }
            }
        }
        return super.resolveLocale(request);
    }
}
