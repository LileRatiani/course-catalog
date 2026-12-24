package com.example.course_catalog;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:i18n-tests;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
class LocalizationTests {

    private static final String SHORT_TITLE_COURSE = """
            {"title": "x", "level": "BEGINNER", "price": 10, "durationHours": 5, "instructorId": 1}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void georgianIsTheDefaultLanguage() throws Exception {
        mockMvc.perform(get("/api/courses/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("ვერ მოიძებნა"))
                .andExpect(jsonPath("$.message").value("კურსი id-ით 999999 ვერ მოიძებნა"));
    }

    @Test
    void acceptLanguageHeaderSelectsEnglish() throws Exception {
        mockMvc.perform(get("/api/courses/999999").header(HttpHeaders.ACCEPT_LANGUAGE, "en-US,en;q=0.9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Course with id 999999 was not found"));
    }

    @Test
    void langParameterOverridesHeader() throws Exception {
        mockMvc.perform(get("/api/students/999999").param("lang", "en").header(HttpHeaders.ACCEPT_LANGUAGE, "ka"))
                .andExpect(jsonPath("$.message").value("Student with id 999999 was not found"));
        mockMvc.perform(get("/api/students/999999").param("lang", "ka").header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(jsonPath("$.message").value("სტუდენტი id-ით 999999 ვერ მოიძებნა"));
    }

    @Test
    void unsupportedLanguageFallsBackToGeorgian() throws Exception {
        mockMvc.perform(get("/api/instructors/999999").header(HttpHeaders.ACCEPT_LANGUAGE, "fr-FR"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("ინსტრუქტორი id-ით 999999 ვერ მოიძებნა"));
    }

    @Test
    void validationMessagesAreTranslated() throws Exception {
        mockMvc.perform(post("/api/courses").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content(SHORT_TITLE_COURSE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("არასწორი მოთხოვნა"))
                .andExpect(jsonPath("$.fieldErrors.title").value("სათაური უნდა შეიცავდეს 3-დან 100-მდე სიმბოლოს"));

        mockMvc.perform(post("/api/courses").with(httpBasic("admin", "admin123"))
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                        .contentType(MediaType.APPLICATION_JSON).content(SHORT_TITLE_COURSE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").value("Title must be between 3 and 100 characters"));
    }

    @Test
    void businessRuleErrorsAreTranslated() throws Exception {
        String body = """
                {"firstName": "Ana", "lastName": "Test", "email": "dup.i18n@example.com"}
                """;
        mockMvc.perform(post("/api/students").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/students").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("კონფლიქტი"))
                .andExpect(jsonPath("$.fieldErrors.email").value("ეს ელფოსტა უკვე გამოიყენება სხვა სტუდენტის მიერ"));
    }

    @Test
    void deleteReturnsTranslatedStatusMessage() throws Exception {
        long georgianId = createStudent("delete.ka@example.com");
        mockMvc.perform(delete("/api/students/" + georgianId).with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("სტუდენტი (id " + georgianId + ") წარმატებით წაიშალა"));

        long englishId = createStudent("delete.en@example.com");
        mockMvc.perform(delete("/api/students/" + englishId).with(httpBasic("admin", "admin123"))
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Student (id " + englishId + ") was deleted successfully"));
    }

    private long createStudent(String email) throws Exception {
        String json = mockMvc.perform(post("/api/students").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\": \"Del\", \"lastName\": \"Me\", \"email\": \"" + email + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
