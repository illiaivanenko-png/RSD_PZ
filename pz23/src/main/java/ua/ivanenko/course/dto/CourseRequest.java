package ua.ivanenko.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Вхідний DTO (створення та оновлення) з правилами валідації. */
public record CourseRequest(
        @NotBlank(message = "must not be blank") String title,
        @NotBlank(message = "must not be blank") String instructor,
        @NotNull(message = "must not be null") @Positive(message = "must be positive") Integer credits,
        @Size(max = 500, message = "must be at most 500 characters") String description
) {
}
