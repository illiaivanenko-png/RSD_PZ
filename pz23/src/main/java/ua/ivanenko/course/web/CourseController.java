package ua.ivanenko.course.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ua.ivanenko.course.dto.CourseDetailsDto;
import ua.ivanenko.course.dto.CourseRequest;
import ua.ivanenko.course.dto.CourseSummaryDto;
import ua.ivanenko.course.dto.InstructorCountDto;
import ua.ivanenko.course.dto.PageDto;
import ua.ivanenko.course.service.CourseService;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    public List<CourseSummaryDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CourseDetailsDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<CourseDetailsDto> create(@Valid @RequestBody CourseRequest request) {
        CourseDetailsDto created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public CourseDetailsDto update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** ?page=0&size=10&sort=title,desc&instructor=kovalenko — Spring сам збирає Pageable з параметрів. */
    @GetMapping("/page")
    public PageDto<CourseSummaryDto> page(
            @RequestParam(required = false) String instructor,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.findPage(instructor, pageable);
    }

    /** Дані з SQL-view courses_big. */
    @GetMapping("/big")
    public List<CourseSummaryDto> big() {
        return service.findBig();
    }

    /** Виклик збереженої функції count_courses_by_instructor. */
    @GetMapping("/count-by-instructor")
    public InstructorCountDto countByInstructor(@RequestParam String instructor) {
        return service.countByInstructor(instructor);
    }
}
