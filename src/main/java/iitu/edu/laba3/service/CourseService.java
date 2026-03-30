package iitu.edu.laba3.service;

import iitu.edu.laba3.dto.CourseDto;
import iitu.edu.laba3.entity.Course;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface CourseService {
    CompletableFuture<List<Course>> getAll();
    CompletableFuture<Course> getById(Long id);
    CompletableFuture<Course> save(CourseDto dto);
    CompletableFuture<Void> delete(Long id);
    CourseDto toDto(Course course);
}
