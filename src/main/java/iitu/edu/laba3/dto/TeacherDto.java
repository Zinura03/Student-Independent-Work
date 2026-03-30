package iitu.edu.laba3.dto;

import iitu.edu.laba3.service.validation.UniqueField;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TeacherDto {
    private Long id;

    @NotBlank(message = "Name Cannot be empty")
    @Size(min = 3, max = 20, message = "Name must be between 3 and 20 characters")
    private String teacherName;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    @UniqueField(fieldName = "teacherEmail", message = "Email already exists")
    private String email;

    @NotNull(message = "User id is request")
    private Long userId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getEmail() {return email;}
    public void setEmail(String email) { this.email = email; }
}