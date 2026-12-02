package ua.ivanenko.course.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class CourseViewAndFunctionIntegrationTest extends AbstractIntegrationTest {

    @Test
    void view_returnsOnlyCoursesWithFiveOrMoreCredits() throws Exception {
        saveCourse("Small", "Smith", 3);
        saveCourse("Medium", "Smith", 4);
        saveCourse("Big five", "Smith", 5);
        saveCourse("Big six", "Smith", 6);

        mockMvc.perform(get("/api/courses/big"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Big five"))
                .andExpect(jsonPath("$[1].title").value("Big six"));
    }

    @Test
    void function_countsCoursesOfInstructor() throws Exception {
        saveCourse("A", "Smith", 3);
        saveCourse("B", "Smith", 4);
        saveCourse("C", "Smith", 5);
        saveCourse("D", "Jones", 5);

        mockMvc.perform(get("/api/courses/count-by-instructor").param("instructor", "Smith"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructor").value("Smith"))
                .andExpect(jsonPath("$.count").value(3));
    }

    @Test
    void function_unknownInstructor_returnsZero() throws Exception {
        mockMvc.perform(get("/api/courses/count-by-instructor").param("instructor", "Nobody"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }
}
