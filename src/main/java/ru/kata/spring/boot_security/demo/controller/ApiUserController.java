package ru.kata.spring.boot_security.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.dto.RoleDto;
import ru.kata.spring.boot_security.demo.dto.UserDto;
import ru.kata.spring.boot_security.demo.dto.UserUpsertRequest;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ApiUserController {

    private final UserService userService;
    private final RoleService roleService;

    public ApiUserController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    // текущий пользователь (для topbar/user page)
    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal User authUser) {
        return toDto(authUser);
    }

    // все пользователи (для admin table)
    @GetMapping("/users")
    public java.util.List<UserDto> allUsers() {
        return userService.getAllUsers().stream().map(this::toDto).toList();
    }

    // один пользователь (для заполнения edit modal)
    @GetMapping("/users/{id}")
    public UserDto user(@PathVariable Long id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id " + id));
        return toDto(user);
    }

    // список ролей (для селекта в модалке)
    @GetMapping("/roles")
    public java.util.List<RoleDto> roles() {
        return roleService.getAllRoles().stream()
                .map(r -> new RoleDto(r.getId(), r.getAuthority().replace("ROLE_", "")))
                .toList();
    }

    @PostMapping("/users")
    public UserDto create(@RequestBody UserUpsertRequest req) {
        User saved = userService.createOrUpdate(req);   // сделаем в сервисе
        return toDto(saved);
    }

    @PutMapping("/users/{id}")
    public UserDto update(@PathVariable Long id, @RequestBody UserUpsertRequest req) {
        req.setId(id);
        User saved = userService.createOrUpdate(req);
        return toDto(saved);
    }

    @DeleteMapping("/users/{id}")
    public void delete(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    private UserDto toDto(User user) {
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getAuthority().replace("ROLE_", ""))
                .sorted()
                .toList();
        List<Long> roleIds = user.getRoles().stream()
                .map(Role::getId)
                .toList();
        return new UserDto(user.getId(), user.getName(), user.getSurname(), user.getAge(), user.getEmail(), roles, roleIds);
    }
}
