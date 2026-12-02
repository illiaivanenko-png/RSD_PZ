package ua.ivanenko.course.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.dto.CourseSummaryDto;
import ua.ivanenko.course.dto.InstructorCountDto;
import ua.ivanenko.course.dto.PageDto;
import ua.ivanenko.course.mapper.CourseMapper;
import ua.ivanenko.course.repository.CourseRepository;

class CourseServicePageTest {

    private CourseRepository repository;
    private CourseMapper mapper;
    private CourseServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(CourseRepository.class);
        mapper = mock(CourseMapper.class);
        service = new CourseServiceImpl(repository, mapper);
    }

    private Course course(long id) {
        Course c = new Course();
        c.setId(id);
        return c;
    }

    @Test
    void findPage_withoutFilter_usesFindAllAndMapsMetadata() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by("title"));
        Course a = course(3);
        Course b = course(4);
        Page<Course> page = new PageImpl<>(List.of(a, b), pageable, 5);
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toSummary(a)).thenReturn(new CourseSummaryDto(3L, "A", "X"));
        when(mapper.toSummary(b)).thenReturn(new CourseSummaryDto(4L, "B", "X"));

        PageDto<CourseSummaryDto> result = service.findPage(null, pageable);

        assertThat(result.content()).hasSize(2);
        assertThat(result.page()).isEqualTo(1);
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isEqualTo(5);
        assertThat(result.totalPages()).isEqualTo(3);
        verify(repository, never()).findByInstructorContainingIgnoreCase(
                org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void findPage_withFilter_usesDerivedQuery() {
        Pageable pageable = PageRequest.of(0, 10);
        Course a = course(1);
        when(repository.findByInstructorContainingIgnoreCase("smith", pageable))
                .thenReturn(new PageImpl<>(List.of(a), pageable, 1));
        when(mapper.toSummary(a)).thenReturn(new CourseSummaryDto(1L, "A", "Smith"));

        PageDto<CourseSummaryDto> result = service.findPage("  smith ", pageable);

        assertThat(result.totalElements()).isEqualTo(1);
        verify(repository).findByInstructorContainingIgnoreCase("smith", pageable);
        verify(repository, never()).findAll(pageable);
    }

    @Test
    void findPage_blankFilter_isTreatedAsNoFilter() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PageDto<CourseSummaryDto> result = service.findPage("   ", pageable);

        assertThat(result.content()).isEmpty();
        verify(repository).findAll(pageable);
    }

    @Test
    void findBig_mapsRowsFromView() {
        Course a = course(1);
        when(repository.findBigCourses()).thenReturn(List.of(a));
        when(mapper.toSummary(a)).thenReturn(new CourseSummaryDto(1L, "A", "X"));

        assertThat(service.findBig()).hasSize(1);
    }

    @Test
    void countByInstructor_callsFunction() {
        when(repository.countByInstructorFunction("Smith")).thenReturn(3L);

        InstructorCountDto result = service.countByInstructor("Smith");

        assertThat(result.instructor()).isEqualTo("Smith");
        assertThat(result.count()).isEqualTo(3L);
    }
}
