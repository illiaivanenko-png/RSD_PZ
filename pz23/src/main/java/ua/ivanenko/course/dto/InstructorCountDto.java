package ua.ivanenko.course.dto;

/** Результат виклику збереженої функції count_courses_by_instructor. */
public record InstructorCountDto(String instructor, long count) {
}
