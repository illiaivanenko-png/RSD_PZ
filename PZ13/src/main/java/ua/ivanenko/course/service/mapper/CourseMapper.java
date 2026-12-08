package ua.ivanenko.course.service.mapper;

import org.springframework.stereotype.Component;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.web.dto.CourseCardDto;
import ua.ivanenko.course.web.dto.CourseDetailDto;
import ua.ivanenko.course.web.dto.CourseRequest;

@Component
public class CourseMapper {

    public CourseCardDto toCard(Course entity) {
        return new CourseCardDto(entity.getId(), entity.getTitle(), entity.getInstructor(),
                entity.getCredits(), entity.getLevel());
    }

    public CourseDetailDto toDetail(Course entity) {
        return new CourseDetailDto(entity.getId(), entity.getTitle(), entity.getInstructor(),
                entity.getCredits(), entity.getLevel(), entity.getDescription());
    }

    /** id тут не встановлюється — його призначає репозиторій. */
    public Course toDomain(CourseRequest request) {
        Course course = new Course();
        course.setTitle(request.title());
        course.setInstructor(request.instructor());
        course.setCredits(request.credits());
        course.setLevel(request.level());
        course.setDescription(request.description());
        return course;
    }
}
