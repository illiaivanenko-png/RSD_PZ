package ua.ivanenko.course.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import ua.ivanenko.course.dto.CourseSummaryDto;
import ua.ivanenko.course.dto.InstructorCountDto;
import ua.ivanenko.course.dto.PageDto;
import ua.ivanenko.course.service.CourseService;

@WebMvcTest(CourseController.class)
class CoursePageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService service;

    @Test
    void page_returnsPageDtoWithMetadata() throws Exception {
        when(service.findPage(isNull(), any(Pageable.class))).thenReturn(
                new PageDto<>(List.of(new CourseSummaryDto(1L, "Java", "Smith")), 0, 10, 25, 3));

        mockMvc.perform(get("/api/courses/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Java"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void page_requestParamsAreConvertedToPageable() throws Exception {
        when(service.findPage(eq("smith"), any(Pageable.class))).thenReturn(
                new PageDto<>(List.of(), 1, 5, 0, 0));

        mockMvc.perform(get("/api/courses/page")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "title,desc")
                        .param("instructor", "smith"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(service).findPage(eq("smith"), captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("title").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void page_defaults_sizeTenSortedById() throws Exception {
        when(service.findPage(isNull(), any(Pageable.class))).thenReturn(
                new PageDto<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/api/courses/page")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(service).findPage(isNull(), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getSort().getOrderFor("id")).isNotNull();
    }

    @Test
    void big_returnsList() throws Exception {
        when(service.findBig()).thenReturn(List.of(new CourseSummaryDto(2L, "Spring", "Melnyk")));

        mockMvc.perform(get("/api/courses/big"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(2));
    }

    @Test
    void countByInstructor_returnsCount() throws Exception {
        when(service.countByInstructor("Smith")).thenReturn(new InstructorCountDto("Smith", 4));

        mockMvc.perform(get("/api/courses/count-by-instructor").param("instructor", "Smith"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructor").value("Smith"))
                .andExpect(jsonPath("$.count").value(4));
    }

    @Test
    void countByInstructor_withoutParam_returns400InCommonFormat() throws Exception {
        mockMvc.perform(get("/api/courses/count-by-instructor"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }
}
