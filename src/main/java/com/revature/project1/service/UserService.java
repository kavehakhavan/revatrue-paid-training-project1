
package com.revature.project1.service;

import com.revature.project1.controller.dto.UserRequestDTO;
import com.revature.project1.controller.dto.UserResponseDTO;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    // Constructor Injection
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Create User (Customer, Employee, or Admin)
    public UserResponseDTO createUser(UserRequestDTO request, String role) {

        validateUserRequest(request);
        String validatedRole = validateRole(role);

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRole(validatedRole);
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        User savedUser = userRepository.save(user);

        return convertToResponseDTO(savedUser);
    }

    // Register Customer
    public UserResponseDTO registerUser(UserRequestDTO request) {
        return createUser(request, "CUSTOMER");
    }

    // Login
    @Transactional(readOnly = true)
    public UserResponseDTO login(UserRequestDTO request) {

        if (isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and password are required");
        }

        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        return convertToResponseDTO(user);
    }

    // View All Users
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream().map(this::convertToResponseDTO).toList();
    }

    // View User By ID
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long userId) {
        User user = findUserEntity(userId);
        return convertToResponseDTO(user);
    }

    // View User By Username
    @Transactional(readOnly = true)
    public UserResponseDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return convertToResponseDTO(user);
    }

    // View User By Email
    @Transactional(readOnly = true)
    public UserResponseDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return convertToResponseDTO(user);
    }

    // View Users By Role
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getUsersByRole(String role) {
        String validatedRole = validateRole(role);
        return userRepository.findByRole(validatedRole).stream().map(this::convertToResponseDTO).toList();
    }

    // Update User Information
    public UserResponseDTO updateUser(Long userId, UserRequestDTO request) {

        User user = findUserEntity(userId);
        // Update Username
        if (request.getUsername() != null) {
            if (isBlank(request.getUsername())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username cannot be empty");
            }
            if (!user.getUsername().equals(request.getUsername()) && userRepository.existsByUsername(request.getUsername())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
            }
            user.setUsername(request.getUsername());
        }
        // Update Password
        if (request.getPassword() != null) {
            if (isBlank(request.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password cannot be empty");
            }
            user.setPassword(request.getPassword());
        }
        // Update Email
        if (request.getEmail() != null) {
            if (isBlank(request.getEmail())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be empty");
            }
            if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
            }
            user.setEmail(request.getEmail());
        }
        // Update First Name
        if (request.getFirstName() != null) {

            if (isBlank(request.getFirstName())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name cannot be empty");
            }
            user.setFirstName(request.getFirstName());
        }
        // Update Last Name
        if (request.getLastName() != null) {
            if (isBlank(request.getLastName())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Last name cannot be empty");
            }
            user.setLastName(request.getLastName());
        }

        User updatedUser = userRepository.save(user);
        return convertToResponseDTO(updatedUser);
    }

    // Delete User
    public void deleteUser(Long userId) {
        User user = findUserEntity(userId);
        userRepository.delete(user);
    }


    // Helper Methods
    // Find User Entity
    private User findUserEntity(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with ID: " + userId));
    }

    // Validate Role
    private String validateRole(String role) {
        if (isBlank(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role is required");
        }

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);

        if (!normalizedRole.equals("CUSTOMER") && !normalizedRole.equals("EMPLOYEE") && !normalizedRole.equals("ADMIN")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user role");
        }

        return normalizedRole;
    }

    // Validate User Request
    private void validateUserRequest(UserRequestDTO request) {

        if (isBlank(request.getUsername()) || isBlank(request.getPassword()) || isBlank(request.getEmail()) || isBlank(request.getFirstName()) || isBlank(request.getLastName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All user fields are required");
        }
    }

    // Check Null or Empty String
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // Convert User Entity to Response DTO
    private UserResponseDTO convertToResponseDTO(User user) {
        return new UserResponseDTO(user.getUserId(), user.getUsername(), user.getRole(), user.getEmail(), user.getFirstName(), user.getLastName());
    }
}
