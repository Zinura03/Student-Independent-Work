package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.StudentDto;
import iitu.edu.laba3.entity.Course;
import iitu.edu.laba3.entity.Student;
import iitu.edu.laba3.entity.User;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.CourseRepository;
import iitu.edu.laba3.repository.StudentRepository;
import iitu.edu.laba3.repository.UserRepository;
import iitu.edu.laba3.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository students;
    private final UserRepository users;
    private final CourseRepository courses;

    @Autowired
    public StudentServiceImpl(StudentRepository students,
                              UserRepository users,
                              CourseRepository courses) {
        this.students = students;
        this.users = users;
        this.courses = courses;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<Student>> getAll() {
        return CompletableFuture.completedFuture(students.findAll());
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Student> getById(Long id) {
        Student student = students.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found: " + id));
        return CompletableFuture.completedFuture(student);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Student> save(StudentDto dto) {
        if (dto == null) throw new IllegalStateException("StudentDto is null");

        String name = dto.getStudentName();
        String email = dto.getEmail();

        if (name == null || name.isBlank())
            throw new IllegalStateException("Student name cannot be empty");
        if (email == null || email.isBlank())
            throw new IllegalStateException("Email cannot be empty");

        User user = users.findById(dto.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found: " + dto.getUserId()));

        Student student = (dto.getId() != null) ? getById(dto.getId()).join() : new Student();

        student.setStudentName(name.trim());
        student.setEmail(email.trim());
        student.setUser(user);

        Student saved = students.save(student);
        return CompletableFuture.completedFuture(saved);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!students.existsById(id)) {
            throw new NotFoundException("Student not found: " + id);
        }
        students.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> enroll(Long studentId, Long courseId) {
        Student student = getById(studentId).join();
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseId));

        student.getCourses().add(course);
        students.save(student);
        return CompletableFuture.completedFuture(null);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> unenroll(Long studentId, Long courseId) {
        Student student = getById(studentId).join();
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseId));

        student.getCourses().remove(course);
        students.save(student);
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public StudentDto toDto(Student student) {
        StudentDto dto = new StudentDto();
        dto.setId(student.getId());
        dto.setStudentName(student.getStudentName());
        dto.setEmail(student.getEmail());
        dto.setUserId(student.getUser() != null ? student.getUser().getId() : null);
        return dto;
    }
}