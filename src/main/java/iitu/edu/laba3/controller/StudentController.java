package iitu.edu.laba3.controller;

import iitu.edu.laba3.dto.StudentDto;
import iitu.edu.laba3.entity.Student;
import iitu.edu.laba3.service.CourseService;
import iitu.edu.laba3.service.StudentService;
import iitu.edu.laba3.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final UserService userService;
    private final CourseService courseService;

    @Autowired
    public StudentController(StudentService studentService,
                             UserService userService,
                             CourseService courseService) {
        this.studentService = studentService;
        this.userService = userService;
        this.courseService = courseService;
    }

    @GetMapping
    public DeferredResult<ModelAndView> list() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();
        studentService.getAll()
                .thenAccept(students -> {
                    ModelAndView mav = new ModelAndView("students/list");
                    mav.addObject("students", students);
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading students: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @GetMapping("/new")
    public DeferredResult<ModelAndView> createForm() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();
        userService.getAll()
                .thenAccept(users -> {
                    ModelAndView mav = new ModelAndView("students/form");
                    mav.addObject("studentDto", new StudentDto());
                    mav.addObject("users", users);
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading users: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @PostMapping
    public DeferredResult<String> create(@Valid @ModelAttribute("studentDto") StudentDto dto,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            userService.getAll()
                    .thenAccept(users -> {
                        model.addAttribute("users", users);
                        deferredResult.setResult("students/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        studentService.save(dto)
                .thenRun(() -> deferredResult.setResult("redirect:/students"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @GetMapping("/{id}/edit")
    public DeferredResult<ModelAndView> editForm(@PathVariable Long id) {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<Student> studentFuture = studentService.getById(id);
        CompletableFuture<List<Object>> usersFuture = userService.getAll()
                .thenApply(users -> (List<Object>) (List<?>) users);

        CompletableFuture.allOf(studentFuture, usersFuture)
                .thenRun(() -> {
                    ModelAndView mav = new ModelAndView("students/form");
                    mav.addObject("studentDto", studentService.toDto(studentFuture.join()));
                    mav.addObject("users", usersFuture.join());
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading student data: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}")
    public DeferredResult<String> update(@PathVariable Long id,
                                         @Valid @ModelAttribute("studentDto") StudentDto dto,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            userService.getAll()
                    .thenAccept(users -> {
                        model.addAttribute("users", users);
                        deferredResult.setResult("students/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        dto.setId(id);
        studentService.save(dto)
                .thenRun(() -> deferredResult.setResult("redirect:/students"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}/delete")
    public DeferredResult<String> delete(@PathVariable Long id) {
        DeferredResult<String> deferredResult = new DeferredResult<>();
        studentService.delete(id)
                .thenRun(() -> deferredResult.setResult("redirect:/students"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @GetMapping("/{id}/enroll")
    public DeferredResult<ModelAndView> enrollPage(@PathVariable Long id) {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<Student> studentFuture = studentService.getById(id);
        CompletableFuture<List<Object>> coursesFuture = courseService.getAll()
                .thenApply(courses -> (List<Object>) (List<?>) courses);

        CompletableFuture.allOf(studentFuture, coursesFuture)
                .thenRun(() -> {
                    ModelAndView mav = new ModelAndView("students/enroll");
                    mav.addObject("student", studentFuture.join());
                    mav.addObject("courses", coursesFuture.join());
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading enrollment data: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}/enroll")
    public DeferredResult<String> enroll(@PathVariable Long id, @RequestParam Long courseId) {
        DeferredResult<String> deferredResult = new DeferredResult<>();
        studentService.enroll(id, courseId)
                .thenRun(() -> deferredResult.setResult("redirect:/students"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}/unenroll")
    public DeferredResult<String> unenroll(@PathVariable Long id, @RequestParam Long courseId) {
        DeferredResult<String> deferredResult = new DeferredResult<>();
        studentService.unenroll(id, courseId)
                .thenRun(() -> deferredResult.setResult("redirect:/students"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }
}