package ua.ivanenko.course.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.ivanenko.course.domain.Course;

public interface CourseRepository {
    List<Course> findAll();
    Optional<Course> findById(Long id);
    Course save(Course course);
    boolean existsById(Long id);
    void deleteById(Long id);

    /** Пагінований і сортований перелік. */
    Page<Course> findAll(Pageable pageable);

    /** Фільтр за викладачем (містить, без урахування регістру) + пагінація. */
    Page<Course> findByInstructorContainingIgnoreCase(String instructor, Pageable pageable);

    /** Читання з SQL-view courses_big (курси з credits >= 5). */
    List<Course> findBigCourses();

    /** Виклик збереженої функції count_courses_by_instructor. */
    long countByInstructorFunction(String instructor);
}
