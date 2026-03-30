package iitu.edu.laba3.dto;

import iitu.edu.laba3.service.validation.UniqueField;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserDto {
    private Long id;

    @NotBlank(message = "Username cannot be empty")
    @Size(min=3, max=20)
    @UniqueField(fieldName="userName", message="Username already exists")
    private String userName;

    @NotBlank(message="Email cannot be empty")
    @Email
    @UniqueField(fieldName="userEmail", message="Email already exists")
    private String email;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
