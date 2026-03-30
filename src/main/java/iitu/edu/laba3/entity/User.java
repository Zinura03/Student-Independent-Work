package iitu.edu.laba3.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String userName;

    @Column(nullable = false, unique = true)
    private String email;

    @OneToOne(mappedBy = "user")
    private Student student;

    @OneToOne(mappedBy = "user")
    private Teacher teacher;

    public Long getId() { return id; }

    public String getUserName() { return userName; }

    public void setUserName(String userName) { this.userName = userName; }

    public Student getStudent() { return student; }

    public Teacher getTeacher() { return teacher; }

    public String getEmail() { return email; }
    public void  setEmail(String email) { this.email = email; }
}
