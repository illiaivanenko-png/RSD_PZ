package ua.ivanenko.course.mapper;

import org.springframework.stereotype.Component;
import ua.ivanenko.course.domain.Course;
import ua.ivanenko.course.dto.CourseDetailsDto;
import ua.ivanenko.course.dto.CourseRequest;
import ua.ivanenko.course.dto.CourseSummaryDto;

@Component
public class CourseMapper {

    public CourseSummaryDto toSummary(Course course) {
        return new CourseSummaryDto(course.getId(), course.getTitle(), course.getInstructor());
    }

    public CourseDetailsDto toDetails(Course course) {
        return new CourseDetailsDto(course.getId(), course.getTitle(), course.getInstructor(),
                course.getCredits(), course.getDescription());
    }

    public Course toEntity(CourseRequest request) {
        Course course = new Course();
        updateEntity(course, request);
        return course;
    }

    public void updateEntity(Course course, CourseRequest request) {
        course.setTitle(request.title());
        course.setInstructor(request.instructor());
        course.setCredits(request.credits());
        course.setDescription(request.description());
    }
}
