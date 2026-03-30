package iitu.edu.laba3.controller;

import iitu.edu.laba3.dto.CourseDto;
import iitu.edu.laba3.entity.Course;
import iitu.edu.laba3.service.CourseService;
import iitu.edu.laba3.service.StudentService;
import iitu.edu.laba3.service.TeacherService;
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
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final TeacherService teacherService;
    private final StudentService studentService;

    @Autowired
    public CourseController(CourseService courseService,
                            TeacherService teacherService,
                            StudentService studentService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.studentService = studentService;
    }

    @GetMapping
    public DeferredResult<ModelAndView> list() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<List<Course>> coursesFuture = courseService.getAll();
        CompletableFuture<Void> allFuture = CompletableFuture.allOf(coursesFuture);

        allFuture.thenRun(() -> {
            ModelAndView mav = new ModelAndView("courses/list");
            mav.addObject("courses", coursesFuture.join());
            deferredResult.setResult(mav);
        }).exceptionally(ex -> {
            ModelAndView errorMav = new ModelAndView("error");
            errorMav.addObject("message", "Error loading courses: " + ex.getMessage());
            deferredResult.setErrorResult(errorMav);
            return null;
        });

        return deferredResult;
    }

    @GetMapping("/new")
    public DeferredResult<ModelAndView> createForm() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                .thenApply(teachers -> (List<Object>) (List<?>) teachers);
        CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                .thenApply(students -> (List<Object>) (List<?>) students);

        CompletableFuture.allOf(teachersFuture, studentsFuture)
                .thenRun(() -> {
                    ModelAndView mav = new ModelAndView("courses/form");
                    mav.addObject("courseDto", new CourseDto());
                    mav.addObject("teachers", teachersFuture.join());
                    mav.addObject("students", studentsFuture.join());
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading form data: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });

        return deferredResult;
    }

    @PostMapping
    public DeferredResult<String> create(@Valid @ModelAttribute("courseDto") CourseDto dto,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            // Ошибки валидации — возвращаем форму с ошибками (синхронно)
            // Здесь нельзя просто вернуть строку, нужно загрузить данные для формы.
            // Можно вынести загрузку данных в отдельный метод и вызвать синхронно, но лучше
            // сделать асинхронно и вернуть DeferredResult.
            CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                    .thenApply(teachers -> (List<Object>) (List<?>) teachers);
            CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                    .thenApply(students -> (List<Object>) (List<?>) students);
            CompletableFuture.allOf(teachersFuture, studentsFuture)
                    .thenRun(() -> {
                        model.addAttribute("teachers", teachersFuture.join());
                        model.addAttribute("students", studentsFuture.join());
                        deferredResult.setResult("courses/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        courseService.save(dto)
                .thenRun(() -> deferredResult.setResult("redirect:/courses"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });

        return deferredResult;
    }

    @GetMapping("/{id}/edit")
    public DeferredResult<ModelAndView> editForm(@PathVariable Long id) {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<Course> courseFuture = courseService.getById(id);
        CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                .thenApply(teachers -> (List<Object>) (List<?>) teachers);
        CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                .thenApply(students -> (List<Object>) (List<?>) students);

        CompletableFuture.allOf(courseFuture, teachersFuture, studentsFuture)
                .thenRun(() -> {
                    ModelAndView mav = new ModelAndView("courses/form");
                    mav.addObject("courseDto", courseService.toDto(courseFuture.join()));
                    mav.addObject("teachers", teachersFuture.join());
                    mav.addObject("students", studentsFuture.join());
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading course data: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });

        return deferredResult;
    }

    @PostMapping("/{id}")
    public DeferredResult<String> update(@PathVariable Long id,
                                         @Valid @ModelAttribute("courseDto") CourseDto dto,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                    .thenApply(teachers -> (List<Object>) (List<?>) teachers);
            CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                    .thenApply(students -> (List<Object>) (List<?>) students);
            CompletableFuture.allOf(teachersFuture, studentsFuture)
                    .thenRun(() -> {
                        model.addAttribute("teachers", teachersFuture.join());
                        model.addAttribute("students", studentsFuture.join());
                        deferredResult.setResult("courses/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        dto.setId(id);
        courseService.save(dto)
                .thenRun(() -> deferredResult.setResult("redirect:/courses"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });

        return deferredResult;
    }

    @PostMapping("/{id}/delete")
    public DeferredResult<String> delete(@PathVariable Long id) {
        DeferredResult<String> deferredResult = new DeferredResult<>();
        courseService.delete(id)
                .thenRun(() -> deferredResult.setResult("redirect:/courses"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }
}