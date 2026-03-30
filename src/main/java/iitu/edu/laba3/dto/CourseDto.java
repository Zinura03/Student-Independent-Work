package iitu.edu.laba3.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

public class CourseDto {

    private Long id;

    @NotBlank(message = "Name Cannot be empty")
    @Size(min = 3, max = 20, message = "Course must be between 3 and 20 characters")
    private String courseName;

    @NotNull(message = "Teachers id is request")
    private Long teacherId;

    @Size(max = 50, message = "Too many students in a course")
    private Set<Long> studentIds = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }

    public Set<Long> getStudentIds() { return studentIds; }
    public void setStudentIds(Set<Long> studentIds) {
        this.studentIds = (studentIds == null) ? new HashSet<>() : studentIds;
    }
}
