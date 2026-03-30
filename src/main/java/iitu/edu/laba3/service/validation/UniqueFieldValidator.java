package iitu.edu.laba3.service.validation;

import iitu.edu.laba3.entity.Course;
import iitu.edu.laba3.repository.CourseRepository;
import iitu.edu.laba3.repository.StudentRepository;
import iitu.edu.laba3.repository.TeacherRepository;
import iitu.edu.laba3.repository.UserRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

public class UniqueFieldValidator implements ConstraintValidator<UniqueField, String> {

    private String fieldName;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public void initialize(UniqueField constraintAnnotation) {
        fieldName = constraintAnnotation.fieldName();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (value == null || value.isBlank()) return true;

        switch (fieldName) {
            case "userName": return !userRepository.existsByUserName(value);
            case "userEmail": return !userRepository.existsByEmail(value);
            case "teacherEmail": return !teacherRepository.existsByEmail(value);
            case "studentEmail": return !studentRepository.existsByEmail(value);
        }
        return true;    }
}
