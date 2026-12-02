package ua.ivanenko.course.exception;

import java.util.List;

/** Єдиний формат відповіді для всіх помилок. */
public record ErrorResponse(int status, String error, String message, List<String> details) {
}
