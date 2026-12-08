package ua.ivanenko.course.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Вхідний DTO для POST/PUT — без id (його задає сервер). */
public record CourseRequest(
        @NotBlank String title,
        @NotBlank String instructor,
        @NotNull @Positive Integer credits,
        String level,
        String description
) {
}
