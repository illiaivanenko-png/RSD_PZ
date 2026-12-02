package ua.ivanenko.course.repository;

import java.util.List;
import java.util.Optional;
import ua.ivanenko.course.domain.Course;

public interface CourseRepository {
    List<Course> findAll();
    Optional<Course> findById(Long id);
    Course save(Course course);
    boolean existsById(Long id);
    void deleteById(Long id);
}
