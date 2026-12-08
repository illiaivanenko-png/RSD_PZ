package ua.ivanenko.course.service;

import java.util.List;
import ua.ivanenko.course.web.dto.CourseCardDto;
import ua.ivanenko.course.web.dto.CourseDetailDto;
import ua.ivanenko.course.web.dto.CourseRequest;

public interface CourseService {
    /** @param level необов'язковий фільтр за рівнем (null або порожній — без фільтра) */
    List<CourseCardDto> findAll(String level);
    CourseDetailDto findById(Long id);
    CourseDetailDto create(CourseRequest request);
    CourseDetailDto update(Long id, CourseRequest request);
    void delete(Long id);
}
