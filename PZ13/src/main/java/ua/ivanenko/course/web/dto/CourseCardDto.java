package ua.ivanenko.course.web.dto;

/** DTO для переліку (картка): id + ключові поля. */
public record CourseCardDto(Long id, String title, String instructor, Integer credits, String level) {
}
