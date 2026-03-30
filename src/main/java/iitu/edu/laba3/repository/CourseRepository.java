package iitu.edu.laba3.repository;

import iitu.edu.laba3.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {}
