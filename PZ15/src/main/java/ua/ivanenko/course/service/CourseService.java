package ua.ivanenko.course.service;

import java.util.List;
import ua.ivanenko.course.dto.CourseDetailsDto;
import ua.ivanenko.course.dto.CourseRequest;
import ua.ivanenko.course.dto.CourseSummaryDto;

public interface CourseService {
    List<CourseSummaryDto> findAll();
    CourseDetailsDto findById(Long id);
    CourseDetailsDto create(CourseRequest request);
    CourseDetailsDto update(Long id, CourseRequest request);
    void delete(Long id);
}
