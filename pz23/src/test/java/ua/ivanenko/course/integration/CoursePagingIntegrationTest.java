package ua.ivanenko.course.integration;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class CoursePagingIntegrationTest extends AbstractIntegrationTest {

    private void createCourses(int count, String instructor) {
        for (int i = 1; i <= count; i++) {
            saveCourse(String.format("Course %02d", i), instructor, 4);
        }
    }

    @Test
    void firstPage_returnsTenOfTwentyFive() throws Exception {
        createCourses(25, "Smith");

        mockMvc.perform(get("/api/courses/page").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void lastPage_returnsRemainingFive() throws Exception {
        createCourses(25, "Smith");

        mockMvc.perform(get("/api/courses/page").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.totalElements").value(25));
    }

    @Test
    void sortByTitleDescending_putsLastTitleFirst() throws Exception {
        createCourses(25, "Smith");

        mockMvc.perform(get("/api/courses/page").param("size", "5").param("sort", "title,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Course 25"))
                .andExpect(jsonPath("$.content[4].title").value("Course 21"));
    }

    @Test
    void sortByTitleAscending_putsFirstTitleFirst() throws Exception {
        createCourses(25, "Smith");

        mockMvc.perform(get("/api/courses/page").param("size", "5").param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Course 01"));
    }

    @Test
    void filterByInstructor_isCaseInsensitiveAndKeepsMetadata() throws Exception {
        createCourses(7, "Smith");
        createCourses(18, "Jones");

        mockMvc.perform(get("/api/courses/page").param("instructor", "smith").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(7))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.content[*].instructor", everyItem(equalTo("Smith"))));
    }

    @Test
    void unknownSortProperty_returns400InCommonFormat() throws Exception {
        createCourses(3, "Smith");

        mockMvc.perform(get("/api/courses/page").param("sort", "doesNotExist,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void emptyTable_returnsEmptyPage() throws Exception {
        mockMvc.perform(get("/api/courses/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }
}
