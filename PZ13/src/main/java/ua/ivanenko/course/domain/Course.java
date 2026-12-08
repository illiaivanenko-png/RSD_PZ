package ua.ivanenko.course.domain;

/** Предметна область: навчальний курс. Без Spring-анотацій. */
public class Course {
    private Long id;
    private String title;
    private String instructor;
    private Integer credits;
    private String level;
    private String description;

    public Course() {
    }

    public Course(Long id, String title, String instructor, Integer credits, String level, String description) {
        this.id = id;
        this.title = title;
        this.instructor = instructor;
        this.credits = credits;
        this.level = level;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
