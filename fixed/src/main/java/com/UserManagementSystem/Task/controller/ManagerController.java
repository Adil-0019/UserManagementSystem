package com.UserManagementSystem.Task.controller;

import com.UserManagementSystem.Task.dto.CreateUserRequest;
import com.UserManagementSystem.Task.entity.Task;
import com.UserManagementSystem.Task.entity.User;
import com.UserManagementSystem.Task.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/manager")
@PreAuthorize("hasRole('Manager')")
public class ManagerController {

    private final UserService userService;

    public ManagerController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Manager can ONLY create a user with the "User" role.
     * If the request contains any other role, it is rejected.
     *
     * Example body:
     * {
     *   "name": "John Smith",
     *   "email": "john@example.com",
     *   "password": "Hello@123",
     *   "roles": ["User"]
     * }
     */
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        Set<String> allowedRoles = Set.of("User");
        for (String role : request.getRoles()) {
            if (!allowedRoles.contains(role)) {
                throw new RuntimeException(
                    "Managers can only create users with the 'User' role. Requested role not allowed: " + role
                );
            }
        }
        return ResponseEntity.ok(userService.createUser(request));
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/{id}/tasks")
    public ResponseEntity<List<Task>> getUserTasks(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getTasksForUser(id));
    }

    @PostMapping("/users/{id}/tasks")
    public ResponseEntity<Task> assignTask(@PathVariable Long id,
                                           @RequestBody Task task) {
        return ResponseEntity.ok(userService.assignTaskToUser(id, task));
    }
}
