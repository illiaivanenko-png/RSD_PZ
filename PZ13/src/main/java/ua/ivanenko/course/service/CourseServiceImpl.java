package ua.ivanenko.course.service;

import java.util.List;
import org.springframework.stereotype.Service;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.exception.CourseNotFoundException;
import ua.ivanenko.course.repository.CourseRepository;
import ua.ivanenko.course.service.mapper.CourseMapper;
import ua.ivanenko.course.web.dto.CourseCardDto;
import ua.ivanenko.course.web.dto.CourseDetailDto;
import ua.ivanenko.course.web.dto.CourseRequest;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository repository;
    private final CourseMapper mapper;

    public CourseServiceImpl(CourseRepository repository, CourseMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<CourseCardDto> findAll(String level) {
        return repository.findAll().stream()
                .filter(course -> level == null || level.isBlank() || level.equalsIgnoreCase(course.getLevel()))
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public CourseDetailDto findById(Long id) {
        Course course = repository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
        return mapper.toDetail(course);
    }

    @Override
    public CourseDetailDto create(CourseRequest request) {
        Course saved = repository.save(mapper.toDomain(request));
        return mapper.toDetail(saved);
    }

    @Override
    public CourseDetailDto update(Long id, CourseRequest request) {
        repository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
        Course updated = mapper.toDomain(request);
        updated.setId(id);
        return mapper.toDetail(repository.save(updated));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new CourseNotFoundException(id);
        }
    }
}
