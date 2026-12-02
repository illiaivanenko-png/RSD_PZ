package ua.ivanenko.course.dto;

/** Повний DTO деталей курсу. */
public record CourseDetailsDto(Long id, String title, String instructor, Integer credits, String description) {
}
