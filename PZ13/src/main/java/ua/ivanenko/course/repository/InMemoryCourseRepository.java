package ua.ivanenko.course.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;
import ua.ivanenko.course.domain.Course;

/** Модуль 1 — без бази даних, тому зберігаємо в пам'яті. */
@Repository
public class InMemoryCourseRepository implements CourseRepository {

    private final Map<Long, Course> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Course> findAll() {
        List<Course> all = new ArrayList<>(storage.values());
        all.sort(Comparator.comparing(Course::getId));
        return all;
    }

    @Override
    public Optional<Course> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Course save(Course entity) {
        if (entity.getId() == null) {
            entity.setId(sequence.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
