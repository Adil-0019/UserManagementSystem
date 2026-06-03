package com.UserManagementSystem.Task.controller;

import com.UserManagementSystem.Task.dto.CreateUserRequest;
import com.UserManagementSystem.Task.entity.User;
import com.UserManagementSystem.Task.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('Admin')")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Admin can create a user with ANY role (User, Manager, or even Admin).
     * The caller specifies the roles in the request body.
     *
     * Example body:
     * {
     *   "name": "Jane Doe",
     *   "email": "jane@example.com",
     *   "password": "Secret@123",
     *   "roles": ["Manager"]
     * }
     */
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(userService.createUser(request));
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id,
                                           @Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(id, user));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    @PostMapping("/users/{id}/roles")
    public ResponseEntity<User> assignRoles(@PathVariable Long id,
                                            @RequestBody Set<String> roleNames) {
        return ResponseEntity.ok(userService.assignRolesToUser(id, roleNames));
    }
}
