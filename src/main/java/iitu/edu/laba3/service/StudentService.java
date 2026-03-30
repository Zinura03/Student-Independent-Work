package iitu.edu.laba3.service;

import iitu.edu.laba3.dto.StudentDto;
import iitu.edu.laba3.entity.Student;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface StudentService {
    CompletableFuture<List<Student>> getAll();
    CompletableFuture<Student> getById(Long id);
    CompletableFuture<Student> save(StudentDto dto);
    CompletableFuture<Void> delete(Long id);
    CompletableFuture<Void> enroll(Long studentId, Long courseId);
    CompletableFuture<Void> unenroll(Long studentId, Long courseId);
    StudentDto toDto(Student student);
}