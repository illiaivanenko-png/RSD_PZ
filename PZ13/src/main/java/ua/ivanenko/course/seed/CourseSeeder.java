package ua.ivanenko.course.seed;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.repository.CourseRepository;

/** Наповнює сховище стартовими записами при запуску застосунку. */
@Component
public class CourseSeeder implements ApplicationRunner {

    private final CourseRepository repository;

    public CourseSeeder(CourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        repository.save(new Course(null, "Java Basics", "Petrenko", 5, "Beginner", "Syntax, OOP and collections"));
        repository.save(new Course(null, "Spring Boot", "Ivanenko", 6, "Intermediate", "REST API without a database"));
        repository.save(new Course(null, "Databases", "Kovalenko", 4, "Intermediate", "SQL and relational modelling"));
        repository.save(new Course(null, "Microservices", "Shevchenko", 6, "Advanced", "Service design and messaging"));
        repository.save(new Course(null, "Algorithms", "Bondarenko", 5, "Beginner", "Sorting, searching, complexity"));
    }
}
