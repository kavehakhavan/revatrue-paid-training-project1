package com.revature.project1;

import com.revature.project1.controller.dto.UserRequestDTO;
import com.revature.project1.controller.dto.UserResponseDTO;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.User;

import com.revature.project1.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    // ==============================
    // CREATE AND REGISTER USER TESTS
    // ==============================

    @Test
    @DisplayName("Successfully register a customer")
    void registerUser_Success() {

        // Arrange
        UserRequestDTO request = createUserRequest();

        when(userRepository.existsByUsername("john"))
                .thenReturn(false);

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User entity = invocation.getArgument(0);
                    entity.setUserId(1L);
                    return entity;
                });

        // Act
        UserResponseDTO response =
                userService.registerUser(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("john", response.getUsername());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("John", response.getFirstName());
        assertEquals("Smith", response.getLastName());

        verify(userRepository).existsByUsername("john");
        verify(userRepository).existsByEmail("john@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Successfully create an administrator")
    void createUser_AdminSuccess() {

        // Arrange
        UserRequestDTO request = createUserRequest();

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User entity = invocation.getArgument(0);
                    entity.setUserId(8L);
                    return entity;
                });

        // Act
        UserResponseDTO response =
                userService.createUser(request, " admin ");

        // Assert
        assertNotNull(response);
        assertEquals(8L, response.getUserId());
        assertEquals("ADMIN", response.getRole());

        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Fail registration when username already exists")
    void registerUser_DuplicateUsername() {

        // Arrange
        UserRequestDTO request = createUserRequest();

        when(userRepository.existsByUsername("john"))
                .thenReturn(true);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(request)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        assertEquals("Username already exists",
                exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Fail registration when email already exists")
    void registerUser_DuplicateEmail() {

        // Arrange
        UserRequestDTO request = createUserRequest();

        when(userRepository.existsByUsername("john"))
                .thenReturn(false);

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(true);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(request)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        assertEquals("Email already exists",
                exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Fail registration when required fields are missing")
    void registerUser_MissingFields() {

        // Arrange
        UserRequestDTO request = createUserRequest();
        request.setUsername("");

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("All user fields are required",
                exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Fail user creation when role is invalid")
    void createUser_InvalidRole() {

        // Arrange
        UserRequestDTO request = createUserRequest();

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.createUser(request, "MANAGER")
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Invalid user role",
                exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Fail user creation when role is missing")
    void createUser_MissingRole() {

        // Arrange
        UserRequestDTO request = createUserRequest();

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.createUser(request, null)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Role is required",
                exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }

    // ==============================
    // LOGIN TESTS
    // ==============================

    @Test
    @DisplayName("Successfully login with valid credentials")
    void login_Success() {

        // Arrange
        User user = createUserEntity();
        UserRequestDTO request = createUserRequest();

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        // Act
        UserResponseDTO response = userService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("john", response.getUsername());
        assertEquals("CUSTOMER", response.getRole());

        verify(userRepository).findByUsername("john");
    }

    @Test
    @DisplayName("Fail login when username does not exist")
    void login_UserNotFound() {

        // Arrange
        UserRequestDTO request = createUserRequest();

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.login(request)
        );

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        assertEquals("Invalid username or password",
                exception.getReason());

        verify(userRepository).findByUsername("john");
    }

    @Test
    @DisplayName("Fail login when password is incorrect")
    void login_IncorrectPassword() {

        // Arrange
        User user = createUserEntity();
        UserRequestDTO request = createUserRequest();

        request.setPassword("wrongPassword");

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.login(request)
        );

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        assertEquals("Invalid username or password",
                exception.getReason());
    }

    @Test
    @DisplayName("Fail login when credentials are missing")
    void login_MissingCredentials() {

        // Arrange
        UserRequestDTO request = createUserRequest();
        request.setPassword("");

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.login(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Username and password are required",
                exception.getReason());

        verifyNoInteractions(userRepository);
    }

    // ==============================
    // VIEW USER TESTS
    // ==============================

    @Test
    @DisplayName("Successfully retrieve all users")
    void getAllUsers_Success() {

        // Arrange
        User user = createUserEntity();

        when(userRepository.findAll())
                .thenReturn(List.of(user));

        // Act
        List<UserResponseDTO> response =
                userService.getAllUsers();

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("john", response.get(0).getUsername());

        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Successfully retrieve a user by ID")
    void getUserById_Success() {

        // Arrange
        User user = createUserEntity();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        // Act
        UserResponseDTO response =
                userService.getUserById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("john", response.getUsername());

        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("Fail to retrieve a nonexistent user")
    void getUserById_NotFound() {

        // Arrange
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserById(99L)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(userRepository).findById(99L);
    }

    @Test
    @DisplayName("Successfully retrieve a user by username")
    void getUserByUsername_Success() {

        // Arrange
        User user = createUserEntity();

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        // Act
        UserResponseDTO response =
                userService.getUserByUsername("john");

        // Assert
        assertNotNull(response);
        assertEquals("john", response.getUsername());

        verify(userRepository).findByUsername("john");
    }

    @Test
    @DisplayName("Successfully retrieve a user by email")
    void getUserByEmail_Success() {

        // Arrange
        User user = createUserEntity();

        when(userRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(user));

        // Act
        UserResponseDTO response =
                userService.getUserByEmail("john@example.com");

        // Assert
        assertNotNull(response);
        assertEquals("john@example.com", response.getEmail());

        verify(userRepository).findByEmail("john@example.com");
    }

    @Test
    @DisplayName("Successfully retrieve users by role")
    void getUsersByRole_Success() {

        // Arrange
        User user = createUserEntity();

        when(userRepository.findByRole("CUSTOMER"))
                .thenReturn(List.of(user));

        // Act
        List<UserResponseDTO> response =
                userService.getUsersByRole("customer");

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("CUSTOMER", response.get(0).getRole());

        verify(userRepository).findByRole("CUSTOMER");
    }

    // ==============================
    // UPDATE USER TESTS
    // ==============================

    @Test
    @DisplayName("Successfully update user information")
    void updateUser_Success() {

        // Arrange
        User user = createUserEntity();

        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("john.updated");
        request.setPassword("newPassword");
        request.setEmail("updated@example.com");
        request.setFirstName("Jonathan");
        request.setLastName("Williams");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByUsername("john.updated"))
                .thenReturn(false);

        when(userRepository.existsByEmail("updated@example.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        UserResponseDTO response =
                userService.updateUser(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals("john.updated", response.getUsername());
        assertEquals("updated@example.com", response.getEmail());
        assertEquals("Jonathan", response.getFirstName());
        assertEquals("Williams", response.getLastName());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("newPassword", user.getPassword());

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Fail update when username is empty")
    void updateUser_EmptyUsername() {

        // Arrange
        User user = createUserEntity();

        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.updateUser(1L, request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Username cannot be empty",
                exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }

    // ==============================
    // DELETE USER TESTS
    // ==============================

    @Test
    @DisplayName("Successfully delete an existing user")
    void deleteUser_Success() {

        // Arrange
        User user = createUserEntity();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        // Act
        userService.deleteUser(1L);

        // Assert
        verify(userRepository).findById(1L);
        verify(userRepository).delete(user);
    }

    // ==============================
    // HELPER METHODS
    // ==============================

    private UserRequestDTO createUserRequest() {

        UserRequestDTO request = new UserRequestDTO();

        request.setUsername("john");
        request.setPassword("demo123");
        request.setEmail("john@example.com");
        request.setFirstName("John");
        request.setLastName("Smith");

        return request;
    }

    private User createUserEntity() {

        User user = new User();

        user.setUserId(1L);
        user.setUsername("john");
        user.setPassword("demo123");
        user.setRole("CUSTOMER");
        user.setEmail("john@example.com");
        user.setFirstName("John");
        user.setLastName("Smith");

        return user;
    }
}