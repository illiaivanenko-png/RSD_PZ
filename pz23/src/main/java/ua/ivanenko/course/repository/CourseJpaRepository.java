package ua.ivanenko.course.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.ivanenko.course.domain.Course;

/** Spring Data інтерфейс; Spring генерує реалізацію під час старту. */
public interface CourseJpaRepository extends JpaRepository<Course, Long> {

    // похідний метод (derived query): WHERE upper(instructor) LIKE upper(%?%)
    Page<Course> findByInstructorContainingIgnoreCase(String instructor, Pageable pageable);

    // читання з SQL-view як з таблиці
    @Query(value = "SELECT * FROM courses_big ORDER BY id", nativeQuery = true)
    List<Course> findBigCourses();

    // виклик збереженої функції PostgreSQL
    @Query(value = "SELECT count_courses_by_instructor(:instructor)", nativeQuery = true)
    Long countByInstructorFunction(@Param("instructor") String instructor);
}
