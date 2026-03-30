package iitu.edu.laba3.service;

import iitu.edu.laba3.dto.TeacherDto;
import iitu.edu.laba3.entity.Teacher;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface TeacherService {
    CompletableFuture<List<Teacher>> getAll();
    CompletableFuture<Teacher> getById(Long id);
    CompletableFuture<Teacher> save(TeacherDto dto);
    CompletableFuture<Void> delete(Long id);
    TeacherDto toDto(Teacher teacher);
}
