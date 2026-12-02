package ua.ivanenko.course.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.dto.CourseDetailsDto;
import ua.ivanenko.course.dto.CourseRequest;
import ua.ivanenko.course.dto.CourseSummaryDto;
import ua.ivanenko.course.dto.InstructorCountDto;
import ua.ivanenko.course.dto.PageDto;
import ua.ivanenko.course.exception.CourseNotFoundException;
import ua.ivanenko.course.mapper.CourseMapper;
import ua.ivanenko.course.repository.CourseRepository;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository repository;
    private final CourseMapper mapper;

    public CourseServiceImpl(CourseRepository repository, CourseMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<CourseSummaryDto> findAll() {
        return repository.findAll().stream().map(mapper::toSummary).toList();
    }

    @Override
    public CourseDetailsDto findById(Long id) {
        Course course = repository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
        return mapper.toDetails(course);
    }

    @Override
    public CourseDetailsDto create(CourseRequest request) {
        Course saved = repository.save(mapper.toEntity(request));
        return mapper.toDetails(saved);
    }

    @Override
    public CourseDetailsDto update(Long id, CourseRequest request) {
        Course course = repository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
        mapper.updateEntity(course, request);
        return mapper.toDetails(repository.save(course));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CourseNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Override
    public PageDto<CourseSummaryDto> findPage(String instructor, Pageable pageable) {
        Page<Course> page = (instructor == null || instructor.isBlank())
                ? repository.findAll(pageable)
                : repository.findByInstructorContainingIgnoreCase(instructor.trim(), pageable);
        return PageDto.of(page.map(mapper::toSummary));
    }

    @Override
    public List<CourseSummaryDto> findBig() {
        return repository.findBigCourses().stream().map(mapper::toSummary).toList();
    }

    @Override
    public InstructorCountDto countByInstructor(String instructor) {
        return new InstructorCountDto(instructor, repository.countByInstructorFunction(instructor));
    }
}
