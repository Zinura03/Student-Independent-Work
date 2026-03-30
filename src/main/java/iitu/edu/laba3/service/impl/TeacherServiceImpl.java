package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.TeacherDto;
import iitu.edu.laba3.entity.Teacher;
import iitu.edu.laba3.entity.User;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.TeacherRepository;
import iitu.edu.laba3.repository.UserRepository;
import iitu.edu.laba3.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teachers;
    private final UserRepository users;

    @Autowired
    public TeacherServiceImpl(TeacherRepository teachers, UserRepository users) {
        this.teachers = teachers;
        this.users = users;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<Teacher>> getAll() {
        return CompletableFuture.completedFuture(teachers.findAll());
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Teacher> getById(Long id) {
        Teacher teacher = teachers.findById(id)
                .orElseThrow(() -> new NotFoundException("Teacher not found: " + id));
        return CompletableFuture.completedFuture(teacher);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Teacher> save(TeacherDto dto) {
        if (dto == null) throw new IllegalStateException("TeacherDto is null");

        String name = dto.getTeacherName();
        String email = dto.getEmail();

        if (name == null || name.isBlank())
            throw new IllegalStateException("Teacher name cannot be empty");
        if (email == null || email.isBlank())
            throw new IllegalStateException("Email cannot be empty");

        User user = users.findById(dto.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found: " + dto.getUserId()));

        Teacher teacher = (dto.getId() != null) ? getById(dto.getId()).join() : new Teacher();

        teacher.setTeacherName(name.trim());
        teacher.setEmail(email.trim());
        teacher.setUser(user);

        Teacher saved = teachers.save(teacher);
        return CompletableFuture.completedFuture(saved);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!teachers.existsById(id)) {
            throw new NotFoundException("Teacher not found: " + id);
        }
        teachers.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public TeacherDto toDto(Teacher teacher) {
        TeacherDto dto = new TeacherDto();
        dto.setId(teacher.getId());
        dto.setTeacherName(teacher.getTeacherName());
        dto.setEmail(teacher.getEmail());
        dto.setUserId(teacher.getUser() != null ? teacher.getUser().getId() : null);
        return dto;
    }
}