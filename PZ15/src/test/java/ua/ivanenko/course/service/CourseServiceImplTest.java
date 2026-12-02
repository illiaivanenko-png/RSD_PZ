package ua.ivanenko.course.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.dto.CourseDetailsDto;
import ua.ivanenko.course.dto.CourseRequest;
import ua.ivanenko.course.dto.CourseSummaryDto;
import ua.ivanenko.course.exception.CourseNotFoundException;
import ua.ivanenko.course.mapper.CourseMapper;
import ua.ivanenko.course.repository.CourseRepository;

class CourseServiceImplTest {

    private CourseRepository repository;
    private CourseMapper mapper;
    private CourseServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(CourseRepository.class);
        mapper = mock(CourseMapper.class);
        service = new CourseServiceImpl(repository, mapper);
    }

    private Course course(Long id) {
        Course c = new Course();
        c.setId(id);
        c.setTitle("Spring Boot");
        c.setInstructor("Ivanenko");
        c.setCredits(5);
        return c;
    }

    @Test
    void findAll_returnsSummaries() {
        Course c = course(1L);
        CourseSummaryDto summary = new CourseSummaryDto(1L, "Spring Boot", "Ivanenko");
        when(repository.findAll()).thenReturn(List.of(c));
        when(mapper.toSummary(c)).thenReturn(summary);

        List<CourseSummaryDto> result = service.findAll();

        assertThat(result).containsExactly(summary);
    }

    @Test
    void findById_existing_returnsDetails() {
        Course c = course(1L);
        CourseDetailsDto dto = new CourseDetailsDto(1L, "Spring Boot", "Ivanenko", 5, null);
        when(repository.findById(1L)).thenReturn(Optional.of(c));
        when(mapper.toDetails(c)).thenReturn(dto);

        CourseDetailsDto result = service.findById(1L);

        assertThat(result).isEqualTo(dto);
        verify(repository).findById(1L);
    }

    @Test
    void findById_missing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(CourseNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_savesAndReturnsWithAssignedId() {
        CourseRequest request = new CourseRequest("Spring Boot", "Ivanenko", 5, null);
        Course toSave = course(null);
        Course saved = course(7L);
        CourseDetailsDto dto = new CourseDetailsDto(7L, "Spring Boot", "Ivanenko", 5, null);
        when(mapper.toEntity(request)).thenReturn(toSave);
        when(repository.save(toSave)).thenReturn(saved);
        when(mapper.toDetails(saved)).thenReturn(dto);

        CourseDetailsDto result = service.create(request);

        assertThat(result.id()).isEqualTo(7L);
        verify(repository).save(toSave);
    }

    @Test
    void update_existing_updatesAndSaves() {
        CourseRequest request = new CourseRequest("New title", "Ivanenko", 6, "desc");
        Course existing = course(1L);
        CourseDetailsDto dto = new CourseDetailsDto(1L, "New title", "Ivanenko", 6, "desc");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        when(mapper.toDetails(existing)).thenReturn(dto);

        CourseDetailsDto result = service.update(1L, request);

        assertThat(result).isEqualTo(dto);
        verify(mapper).updateEntity(existing, request);
        verify(repository).save(existing);
    }

    @Test
    void update_missing_throwsNotFoundAndDoesNotSave() {
        CourseRequest request = new CourseRequest("New title", "Ivanenko", 6, null);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(CourseNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_existing_deletes() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFoundAndDoesNotDelete() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(CourseNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }
}
