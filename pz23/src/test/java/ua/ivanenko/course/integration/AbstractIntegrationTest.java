package ua.ivanenko.course.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.repository.CourseJpaRepository;

/**
 * Спільний singleton-контейнер Postgres для всіх інтеграційних тестів.
 * Контейнер стартує один раз на JVM; перед кожним тестом таблиця чиститься.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected CourseJpaRepository courseJpaRepository;

    @BeforeEach
    void cleanDatabase() {
        courseJpaRepository.deleteAll();
    }

    protected Course saveCourse(String title, String instructor, int credits) {
        Course course = new Course();
        course.setTitle(title);
        course.setInstructor(instructor);
        course.setCredits(credits);
        course.setDescription("test");
        return courseJpaRepository.save(course);
    }
}
