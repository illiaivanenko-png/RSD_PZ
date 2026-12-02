package ua.ivanenko.course.service;

import java.util.List;
import org.springframework.data.domain.Pageable;
import ua.ivanenko.course.dto.CourseDetailsDto;
import ua.ivanenko.course.dto.CourseRequest;
import ua.ivanenko.course.dto.CourseSummaryDto;
import ua.ivanenko.course.dto.InstructorCountDto;
import ua.ivanenko.course.dto.PageDto;

public interface CourseService {
    List<CourseSummaryDto> findAll();
    CourseDetailsDto findById(Long id);
    CourseDetailsDto create(CourseRequest request);
    CourseDetailsDto update(Long id, CourseRequest request);
    void delete(Long id);

    PageDto<CourseSummaryDto> findPage(String instructor, Pageable pageable);
    List<CourseSummaryDto> findBig();
    InstructorCountDto countByInstructor(String instructor);
}
