package iitu.edu.laba3.controller;

import iitu.edu.laba3.dto.UserDto;
import iitu.edu.laba3.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public DeferredResult<ModelAndView> list() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();
        userService.getAll()
                .thenAccept(users -> {
                    ModelAndView mav = new ModelAndView("users/list");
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

    @GetMapping("/new")
    public ModelAndView createForm() {
        ModelAndView mav = new ModelAndView("users/form");
        mav.addObject("userDto", new UserDto());
        return mav;
    }

    @PostMapping
    public DeferredResult<String> create(@Valid @ModelAttribute("userDto") UserDto dto,
                                         BindingResult result) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            deferredResult.setResult("users/form");
            return deferredResult;
        }

        userService.save(dto)
                .thenRun(() -> deferredResult.setResult("redirect:/users"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @GetMapping("/{id}/edit")
    public DeferredResult<ModelAndView> editForm(@PathVariable Long id) {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();
        userService.getById(id)
                .thenAccept(user -> {
                    ModelAndView mav = new ModelAndView("users/form");
                    mav.addObject("userDto", userService.toDto(user));
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading user: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}")
    public DeferredResult<String> update(@PathVariable Long id,
                                         @Valid @ModelAttribute("userDto") UserDto dto,
                                         BindingResult result) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            deferredResult.setResult("users/form");
            return deferredResult;
        }

        dto.setId(id);
        userService.save(dto)
                .thenRun(() -> deferredResult.setResult("redirect:/users"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}/delete")
    public DeferredResult<String> delete(@PathVariable Long id) {
        DeferredResult<String> deferredResult = new DeferredResult<>();
        userService.delete(id)
                .thenRun(() -> deferredResult.setResult("redirect:/users"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }
}