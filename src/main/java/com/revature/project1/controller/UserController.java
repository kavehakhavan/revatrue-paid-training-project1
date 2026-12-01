
package com.revature.project1.controller;

import com.revature.project1.controller.dto.UserRequestDTO;
import com.revature.project1.controller.dto.UserResponseDTO;
import com.revature.project1.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor Injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Register Customer
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> handleRegisterUser(@RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Create User (Customer, Employee, or Admin)
    @PostMapping("/create")
    public ResponseEntity<UserResponseDTO> handleCreateUser(@RequestBody UserRequestDTO request, @RequestParam String role) {
        UserResponseDTO response = userService.createUser(request, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> handleLogin(@RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    // View All Users

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> handleViewAllUsers() {
        List<UserResponseDTO> response = userService.getAllUsers();
        return ResponseEntity.ok(response);
    }

    // View User By ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> handleViewUserById(@PathVariable Long userId) {
        UserResponseDTO response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }

    // View User By Username
    @GetMapping("/username/{username}")
    public ResponseEntity<UserResponseDTO> handleViewUserByUsername(@PathVariable String username) {
        UserResponseDTO response = userService.getUserByUsername(username);
        return ResponseEntity.ok(response);
    }

    // View User By Email
    @GetMapping("/email")
    public ResponseEntity<UserResponseDTO> handleViewUserByEmail(@RequestParam String email) {
        UserResponseDTO response = userService.getUserByEmail(email);
        return ResponseEntity.ok(response);
    }

    // View Users By Role
    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserResponseDTO>> handleViewUsersByRole(@PathVariable String role) {
        List<UserResponseDTO> response = userService.getUsersByRole(role);
        return ResponseEntity.ok(response);
    }

    // Update User
    @PatchMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> handleUpdateUser(@PathVariable Long userId, @RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.updateUser(userId, request);
        return ResponseEntity.ok(response);
    }

    // Delete User
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> handleDeleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
