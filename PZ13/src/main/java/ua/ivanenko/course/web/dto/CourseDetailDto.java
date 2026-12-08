package ua.ivanenko.course.web.dto;

/** DTO для сторінки курсу: повний набір полів. */
public record CourseDetailDto(Long id, String title, String instructor, Integer credits, String level,
                              String description) {
}
