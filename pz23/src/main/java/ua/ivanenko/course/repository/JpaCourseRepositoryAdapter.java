package ua.ivanenko.course.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import ua.ivanenko.course.domain.Course;

/**
 * Адаптер: реалізує доменний контракт CourseRepository через Spring Data.
 * Сервіс і контролер про JPA нічого не знають (DIP).
 */
@Component
@Primary
@Profile("!inmemory")
public class JpaCourseRepositoryAdapter implements CourseRepository {

    private final CourseJpaRepository jpa;

    public JpaCourseRepositoryAdapter(CourseJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Course> findAll() {
        return jpa.findAll();
    }

    @Override
    public Optional<Course> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Course save(Course course) {
        return jpa.save(course);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<Course> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<Course> findByInstructorContainingIgnoreCase(String instructor, Pageable pageable) {
        return jpa.findByInstructorContainingIgnoreCase(instructor, pageable);
    }

    @Override
    public List<Course> findBigCourses() {
        return jpa.findBigCourses();
    }

    @Override
    public long countByInstructorFunction(String instructor) {
        Long result = jpa.countByInstructorFunction(instructor);
        return result == null ? 0L : result;
    }
}
