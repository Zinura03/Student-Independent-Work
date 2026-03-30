package iitu.edu.laba3.service;

import iitu.edu.laba3.dto.UserDto;
import iitu.edu.laba3.entity.User;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface UserService {
    CompletableFuture<List<User>> getAll();
    CompletableFuture<User> getById(Long id);
    CompletableFuture<User> save(UserDto dto);
    CompletableFuture<Void> delete(Long id);
    UserDto toDto(User user);
}