package ua.ivanenko.course.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ua.ivanenko.course.dto.CourseDetailsDto;
import ua.ivanenko.course.dto.CourseSummaryDto;
import ua.ivanenko.course.exception.CourseNotFoundException;
import ua.ivanenko.course.service.CourseService;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    private static final String VALID_BODY =
            "{\"title\":\"Spring Boot\",\"instructor\":\"Ivanenko\",\"credits\":5,\"description\":\"Intro\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService service;

    // ---------- GET ----------

    @Test
    void getAll_returns200AndList() throws Exception {
        when(service.findAll()).thenReturn(List.of(new CourseSummaryDto(1L, "Spring Boot", "Ivanenko")));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Spring Boot"));
    }

    @Test
    void getById_existing_returns200AndDetails() throws Exception {
        when(service.findById(1L)).thenReturn(new CourseDetailsDto(1L, "Spring Boot", "Ivanenko", 5, "Intro"));

        mockMvc.perform(get("/api/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.credits").value(5))
                .andExpect(jsonPath("$.description").value("Intro"));
    }

    @Test
    void getById_missing_returns404WithStructuredBody() throws Exception {
        when(service.findById(99L)).thenThrow(new CourseNotFoundException(99L));

        mockMvc.perform(get("/api/courses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Course with id 99 not found"))
                .andExpect(jsonPath("$.details").isArray());
    }

    // ---------- POST ----------

    @Test
    void post_valid_returns201() throws Exception {
        when(service.create(any())).thenReturn(new CourseDetailsDto(1L, "Spring Boot", "Ivanenko", 5, "Intro"));

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/courses/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Spring Boot"));
    }

    @Test
    void post_invalid_returns400WithDetails() throws Exception {
        String invalid = "{\"title\":\"\",\"instructor\":\"Ivanenko\",\"credits\":-1}";

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasSize(2)))
                .andExpect(jsonPath("$.details", hasItem(containsString("title"))))
                .andExpect(jsonPath("$.details", hasItem(containsString("credits"))));
    }

    @Test
    void post_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not a json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request"));
    }

    // ---------- PUT ----------

    @Test
    void put_existing_returns200() throws Exception {
        when(service.update(eq(1L), any())).thenReturn(new CourseDetailsDto(1L, "Spring Boot", "Ivanenko", 5, "Intro"));

        mockMvc.perform(put("/api/courses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void put_missing_returns404() throws Exception {
        when(service.update(eq(99L), any())).thenThrow(new CourseNotFoundException(99L));

        mockMvc.perform(put("/api/courses/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ---------- DELETE ----------

    @Test
    void delete_existing_returns204() throws Exception {
        mockMvc.perform(delete("/api/courses/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new CourseNotFoundException(99L)).when(service).delete(99L);

        mockMvc.perform(delete("/api/courses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Course with id 99 not found"));
    }
}
