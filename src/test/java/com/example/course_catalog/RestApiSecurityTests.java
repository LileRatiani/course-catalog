package com.example.course_catalog;

import com.example.course_catalog.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class RestApiSecurityTests {

    private static final String VALID_STUDENT = """
            {"firstName": "Nika", "lastName": "Test", "email": "nika.test@example.com"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void readEndpointsArePublic() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray());
        mockMvc.perform(get("/api/instructors")).andExpect(status().isOk());
        mockMvc.perform(get("/api/students")).andExpect(status().isOk());
    }

    @Test
    void writeEndpointsRequireLogin() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(VALID_STUDENT))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/courses/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mockMvc.perform(get("/api/profile").with(httpBasic("admin", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loggedInUserCanCreateAndDuplicateEmailIsConflict() throws Exception {
        String body = """
                {"firstName": "Dup", "lastName": "Check", "email": "dup.check@example.com"}
                """;
        mockMvc.perform(post("/api/students").with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.email").value("dup.check@example.com"));

        mockMvc.perform(post("/api/students").with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void missingIdReturnsJson404() throws Exception {
        mockMvc.perform(get("/api/courses/999999").header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Course with id 999999 was not found"))
                .andExpect(jsonPath("$.path").value("/api/courses/999999"));
    }

    @Test
    void invalidBodyReturnsJson400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/courses").with(httpBasic("admin", "admin123"))
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"x\", \"price\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed: please check the listed fields"))
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists())
                .andExpect(jsonPath("$.fieldErrors.instructorId").exists());

        mockMvc.perform(post("/api/students").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/courses/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("abc")));
    }

    @Test
    void registeredUserIsStoredWithBcryptAndCanLogIn() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"newbie\", \"password\": \"secret123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newbie"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        String storedHash = appUserRepository.findByUsername("newbie").orElseThrow().getPassword();
        assertThat(storedHash).startsWith("$2").isNotEqualTo("secret123");

        mockMvc.perform(get("/api/profile").with(httpBasic("newbie", "secret123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("newbie"));
    }

    @Test
    void swaggerDocsArePublicAndDescribeBasicAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
                .andExpect(jsonPath("$.paths['/api/courses']").exists())
                .andExpect(jsonPath("$.paths['/api/profile']").exists());
    }
}
