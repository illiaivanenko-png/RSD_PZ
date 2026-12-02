package ua.ivanenko.course.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import ua.ivanenko.course.domain.Course;

/** Стара реалізація з Модуля 1 — активна лише з профілем "inmemory". */
@Repository
@Profile("inmemory")
public class InMemoryCourseRepository implements CourseRepository {

    private final Map<Long, Course> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Course> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Course> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Course save(Course course) {
        if (course.getId() == null) {
            course.setId(sequence.incrementAndGet());
        }
        storage.put(course.getId(), course);
        return course;
    }

    @Override
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }

    @Override
    public Page<Course> findAll(Pageable pageable) {
        return toPage(findAll(), pageable);
    }

    @Override
    public Page<Course> findByInstructorContainingIgnoreCase(String instructor, Pageable pageable) {
        String needle = instructor.toLowerCase();
        List<Course> filtered = findAll().stream()
                .filter(c -> c.getInstructor() != null && c.getInstructor().toLowerCase().contains(needle))
                .toList();
        return toPage(filtered, pageable);
    }

    @Override
    public List<Course> findBigCourses() {
        return findAll().stream()
                .filter(c -> c.getCredits() != null && c.getCredits() >= 5)
                .sorted(Comparator.comparing(Course::getId))
                .toList();
    }

    @Override
    public long countByInstructorFunction(String instructor) {
        return findAll().stream().filter(c -> instructor.equals(c.getInstructor())).count();
    }

    private Page<Course> toPage(List<Course> all, Pageable pageable) {
        List<Course> sorted = new ArrayList<>(all);
        sorted.sort(comparator(pageable.getSort()));
        int from = (int) Math.min(pageable.getOffset(), sorted.size());
        int to = Math.min(from + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(from, to), pageable, sorted.size());
    }

    private Comparator<Course> comparator(Sort sort) {
        Comparator<Course> byId = byProperty("id");
        Comparator<Course> result = null;
        for (Sort.Order order : sort) {
            Comparator<Course> next = byProperty(order.getProperty());
            if (order.isDescending()) {
                next = next.reversed();
            }
            result = (result == null) ? next : result.thenComparing(next);
        }
        return (result == null) ? byId : result.thenComparing(byId);
    }

    private Comparator<Course> byProperty(String property) {
        return switch (property) {
            case "id" -> Comparator.comparing(Course::getId, Comparator.nullsLast(Comparator.<Long>naturalOrder()));
            case "title" -> Comparator.comparing(Course::getTitle, Comparator.nullsLast(Comparator.<String>naturalOrder()));
            case "instructor" -> Comparator.comparing(Course::getInstructor, Comparator.nullsLast(Comparator.<String>naturalOrder()));
            case "credits" -> Comparator.comparing(Course::getCredits, Comparator.nullsLast(Comparator.<Integer>naturalOrder()));
            case "description" -> Comparator.comparing(Course::getDescription, Comparator.nullsLast(Comparator.<String>naturalOrder()));
            default -> throw new IllegalArgumentException("Unknown sort property: " + property);
        };
    }
}
