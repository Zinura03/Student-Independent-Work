package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.CourseDto;
import iitu.edu.laba3.entity.Course;
import iitu.edu.laba3.entity.Student;
import iitu.edu.laba3.entity.Teacher;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.CourseRepository;
import iitu.edu.laba3.repository.StudentRepository;
import iitu.edu.laba3.repository.TeacherRepository;
import iitu.edu.laba3.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courses;
    private final TeacherRepository teachers;
    private final StudentRepository students;

    @Autowired
    public CourseServiceImpl(CourseRepository courses,
                             TeacherRepository teachers,
                             StudentRepository students) {
        this.courses = courses;
        this.teachers = teachers;
        this.students = students;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<Course>> getAll() {
        return CompletableFuture.completedFuture(courses.findAll());
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Course> getById(Long id) {
        Course course = courses.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found: " + id));
        return CompletableFuture.completedFuture(course);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Course> save(CourseDto dto) {
        Course course = (dto.getId() != null) ? getById(dto.getId()).join() : new Course();

        course.setCourseName(dto.getCourseName().trim());

        Teacher teacher = teachers.findById(dto.getTeacherId())
                .orElseThrow(() -> new NotFoundException("Teacher not found: " + dto.getTeacherId()));
        course.setTeacher(teacher);

        Set<Student> newStudents = new HashSet<>();
        if (dto.getStudentIds() != null) {
            for (Long sid : dto.getStudentIds()) {
                Student st = students.findById(sid)
                        .orElseThrow(() -> new NotFoundException("Student not found: " + sid));
                newStudents.add(st);
            }
        }

        course.getStudents().clear();
        course.getStudents().addAll(newStudents);

        Course saved = courses.save(course);
        return CompletableFuture.completedFuture(saved);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!courses.existsById(id)) {
            throw new NotFoundException("Course not found: " + id);
        }
        courses.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public CourseDto toDto(Course course) {
        CourseDto dto = new CourseDto();
        dto.setId(course.getId());
        dto.setCourseName(course.getCourseName());
        dto.setTeacherId(course.getTeacher() != null ? course.getTeacher().getId() : null);

        Set<Long> ids = new HashSet<>();
        if (course.getStudents() != null) {
            for (Student s : course.getStudents()) {
                ids.add(s.getId());
            }
        }
        dto.setStudentIds(ids);
        return dto;
    }
}