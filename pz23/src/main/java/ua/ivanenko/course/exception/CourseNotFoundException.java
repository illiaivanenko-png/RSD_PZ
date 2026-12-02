package ua.ivanenko.course.exception;

/** Статус і тіло відповіді формує GlobalExceptionHandler (без @ResponseStatus). */
public class CourseNotFoundException extends RuntimeException {
    public CourseNotFoundException(Long id) {
        super("Course with id " + id + " not found");
    }
}
