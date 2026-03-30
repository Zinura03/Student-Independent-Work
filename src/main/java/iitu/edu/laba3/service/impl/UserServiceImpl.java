package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.UserDto;
import iitu.edu.laba3.entity.User;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.UserRepository;
import iitu.edu.laba3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    @Autowired
    public UserServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<User>> getAll() {
        return CompletableFuture.completedFuture(users.findAll());
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<User> getById(Long id) {
        User user = users.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
        return CompletableFuture.completedFuture(user);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<User> save(UserDto dto) {
        if (dto == null) throw new IllegalStateException("UserDto is null");

        String name = dto.getUserName();
        String email = dto.getEmail();

        if (name == null || name.isBlank())
            throw new IllegalStateException("Username cannot be empty");
        if (email == null || email.isBlank())
            throw new IllegalStateException("Email cannot be empty");

        User user;
        if (dto.getId() != null) {
            user = getById(dto.getId()).join();
        } else {
            user = new User();
        }

        user.setUserName(name.trim());
        user.setEmail(email.trim());

        User saved = users.save(user);
        return CompletableFuture.completedFuture(saved);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!users.existsById(id)) {
            throw new NotFoundException("User not found: " + id);
        }
        users.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUserName(user.getUserName());
        dto.setEmail(user.getEmail());
        return dto;
    }
}