package ua.ivanenko.course.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import ua.ivanenko.course.domain.Course;

class CourseCrudIntegrationTest extends AbstractIntegrationTest {

    private static final String BODY =
            "{\"title\":\"Spring Data\",\"instructor\":\"Smith\",\"credits\":5,\"description\":\"JPA\"}";

    @Test
    void create_persistsRowInPostgres() throws Exception {
        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Spring Data"));

        assertThat(courseJpaRepository.findAll()).hasSize(1);
        assertThat(courseJpaRepository.findAll().get(0).getInstructor()).isEqualTo("Smith");
    }

    @Test
    void getById_returnsSavedCourse() throws Exception {
        Course saved = saveCourse("Java", "Smith", 4);

        mockMvc.perform(get("/api/courses/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java"))
                .andExpect(jsonPath("$.credits").value(4));
    }

    @Test
    void getById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/courses/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void update_changesRowInPostgres() throws Exception {
        Course saved = saveCourse("Old title", "Jones", 3);

        mockMvc.perform(put("/api/courses/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring Data"));

        Course reloaded = courseJpaRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("Spring Data");
        assertThat(reloaded.getInstructor()).isEqualTo("Smith");
    }

    @Test
    void delete_removesRow_thenGetReturns404() throws Exception {
        Course saved = saveCourse("Java", "Smith", 4);

        mockMvc.perform(delete("/api/courses/" + saved.getId())).andExpect(status().isNoContent());

        assertThat(courseJpaRepository.existsById(saved.getId())).isFalse();
        mockMvc.perform(get("/api/courses/" + saved.getId())).andExpect(status().isNotFound());
    }

    @Test
    void create_invalid_returns400AndDoesNotPersist() throws Exception {
        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"instructor\":\"Smith\",\"credits\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());

        assertThat(courseJpaRepository.count()).isZero();
    }
}
