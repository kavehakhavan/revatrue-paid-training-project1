package com.revature.project1;

import com.revature.project1.controller.dto.ApplicationRequestDTO;
import com.revature.project1.controller.dto.ApplicationResponseDTO;
import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;

import com.revature.project1.repository.ApplicationRepository;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.Application;
import com.revature.project1.repository.entity.User;

import com.revature.project1.service.ApplicationService;
import com.revature.project1.service.AccountService;
import com.revature.project1.service.AccountOwnerService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountService accountService;

    @Mock
    private AccountOwnerService accountOwnerService;

    @InjectMocks
    private ApplicationService applicationService;

    @Test
    @DisplayName("Successfully submit a customer application")
    void createApplication_Success() {

        // Arrange
        User customer = createUser(1L, "CUSTOMER");

        ApplicationRequestDTO request =
                new ApplicationRequestDTO();

        request.setUserId(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> {
                    Application entity = invocation.getArgument(0);
                    entity.setApplicationId(1L);
                    return entity;
                });

        // Act
        ApplicationResponseDTO response =
                applicationService.createApplication(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getApplicationId());
        assertEquals(1L, response.getUserId());
        assertEquals("PENDING", response.getStatus());
        assertNull(response.getEmployeeId());

        verify(applicationRepository).save(any(Application.class));

        verifyNoInteractions(accountService, accountOwnerService);
    }

    @Test
    @DisplayName("Fail application when user ID is missing")
    void createApplication_MissingUserId() {

        // Arrange
        ApplicationRequestDTO request =
                new ApplicationRequestDTO();

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.createApplication(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(applicationRepository);
    }

    @Test
    @DisplayName("Fail application when customer does not exist")
    void createApplication_UserNotFound() {

        // Arrange
        ApplicationRequestDTO request =
                new ApplicationRequestDTO();

        request.setUserId(99L);

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.createApplication(request)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verify(applicationRepository, never())
                .save(any(Application.class));
    }

    @Test
    @DisplayName("Fail application when applicant is not a customer")
    void createApplication_InvalidRole() {

        // Arrange
        User employee = createUser(5L, "EMPLOYEE");

        ApplicationRequestDTO request =
                new ApplicationRequestDTO();

        request.setUserId(5L);

        when(userRepository.findById(5L))
                .thenReturn(Optional.of(employee));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.createApplication(request)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(applicationRepository, never())
                .save(any(Application.class));
    }

    @Test
    @DisplayName("Successfully approve application and create bank account")
    void approveApplication_Success() {

        // Arrange
        Application application = createApplication();
        User employee = createUser(5L, "EMPLOYEE");

        AccountResponseDTO account =
                new AccountResponseDTO(
                        "100000",
                        BigDecimal.ZERO,
                        10L,
                        "ACTIVE"
                );

        when(applicationRepository.findById(1L))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(5L))
                .thenReturn(Optional.of(employee));

        when(accountService.addAccount(any(AccountRequestDTO.class)))
                .thenReturn(account);

        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApplicationResponseDTO response =
                applicationService.approveApplication(1L, 5L);

        // Assert
        assertNotNull(response);
        assertEquals("APPROVED", response.getStatus());
        assertEquals(5L, response.getEmployeeId());

        verify(accountService)
                .addAccount(any(AccountRequestDTO.class));

        verify(accountOwnerService)
                .createAccountOwner(10L, 1L);

        verify(applicationRepository).save(application);
    }

    @Test
    @DisplayName("Administrator successfully approves an application")
    void approveApplication_AdminSuccess() {

        // Arrange
        Application application = createApplication();
        User admin = createUser(8L, "ADMIN");

        AccountResponseDTO account =
                new AccountResponseDTO(
                        "100001",
                        BigDecimal.ZERO,
                        11L,
                        "ACTIVE"
                );

        when(applicationRepository.findById(1L))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(8L))
                .thenReturn(Optional.of(admin));

        when(accountService.addAccount(any(AccountRequestDTO.class)))
                .thenReturn(account);

        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApplicationResponseDTO response =
                applicationService.approveApplication(1L, 8L);

        // Assert
        assertEquals("APPROVED", response.getStatus());
        assertEquals(8L, response.getEmployeeId());

        verify(accountOwnerService)
                .createAccountOwner(11L, 1L);
    }

    @Test
    @DisplayName("Successfully deny application without creating an account")
    void denyApplication_Success() {

        // Arrange
        Application application = createApplication();
        User employee = createUser(5L, "EMPLOYEE");

        when(applicationRepository.findById(1L))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(5L))
                .thenReturn(Optional.of(employee));

        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApplicationResponseDTO response =
                applicationService.denyApplication(1L, 5L);

        // Assert
        assertNotNull(response);
        assertEquals("DENIED", response.getStatus());
        assertEquals(5L, response.getEmployeeId());

        verify(applicationRepository).save(application);

        verifyNoInteractions(accountService, accountOwnerService);
    }

    @Test
    @DisplayName("Fail approval when reviewer is a customer")
    void approveApplication_Forbidden() {

        // Arrange
        Application application = createApplication();
        User customer = createUser(2L, "CUSTOMER");

        when(applicationRepository.findById(1L))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(customer));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.approveApplication(1L, 2L)
        );

        // Assert
        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatusCode());

        verify(applicationRepository, never())
                .save(any(Application.class));

        verifyNoInteractions(accountService, accountOwnerService);
    }

    @Test
    @DisplayName("Fail approval when application is already reviewed")
    void approveApplication_AlreadyReviewed() {

        // Arrange
        Application application = createApplication();
        application.setStatus("APPROVED");

        User employee = createUser(5L, "EMPLOYEE");

        when(applicationRepository.findById(1L))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(5L))
                .thenReturn(Optional.of(employee));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.approveApplication(1L, 5L)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        verify(applicationRepository, never())
                .save(any(Application.class));

        verifyNoInteractions(accountService, accountOwnerService);
    }

    @Test
    @DisplayName("Fail approval when reviewer ID is missing")
    void approveApplication_MissingEmployeeId() {

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.approveApplication(1L, null)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(applicationRepository);
    }

    @Test
    @DisplayName("Successfully retrieve all applications")
    void getAllApplications_Success() {

        // Arrange
        Application application = createApplication();

        when(applicationRepository.findAll())
                .thenReturn(List.of(application));

        // Act
        List<ApplicationResponseDTO> response =
                applicationService.getAllApplications();

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());

        verify(applicationRepository).findAll();
    }

    @Test
    @DisplayName("Successfully retrieve an application by ID")
    void getApplicationById_Success() {

        // Arrange
        Application application = createApplication();

        when(applicationRepository.findById(1L))
                .thenReturn(Optional.of(application));

        // Act
        ApplicationResponseDTO response =
                applicationService.getApplicationById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getApplicationId());

        verify(applicationRepository).findById(1L);
    }

    @Test
    @DisplayName("Fail retrieval when application does not exist")
    void getApplicationById_NotFound() {

        // Arrange
        when(applicationRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.getApplicationById(99L)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());
    }

    @Test
    @DisplayName("Successfully retrieve applications by customer ID")
    void getApplicationsByUserId_Success() {

        // Arrange
        Application application = createApplication();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(application.getUser()));

        when(applicationRepository.findByUserUserId(1L))
                .thenReturn(List.of(application));

        // Act
        List<ApplicationResponseDTO> response =
                applicationService.getApplicationsByUserId(1L);

        // Assert
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getUserId());

        verify(applicationRepository).findByUserUserId(1L);
    }

    @Test
    @DisplayName("Successfully retrieve applications by employee ID")
    void getApplicationsByEmployeeId_Success() {

        // Arrange
        Application application = createApplication();
        User employee = createUser(5L, "EMPLOYEE");

        application.setEmployee(employee);
        application.setStatus("APPROVED");

        when(userRepository.findById(5L))
                .thenReturn(Optional.of(employee));

        when(applicationRepository.findByEmployeeUserId(5L))
                .thenReturn(List.of(application));

        // Act
        List<ApplicationResponseDTO> response =
                applicationService.getApplicationsByEmployeeId(5L);

        // Assert
        assertEquals(1, response.size());
        assertEquals(5L, response.get(0).getEmployeeId());

        verify(applicationRepository).findByEmployeeUserId(5L);
    }

    @Test
    @DisplayName("Successfully retrieve applications by status")
    void getApplicationsByStatus_Success() {

        // Arrange
        Application application = createApplication();

        when(applicationRepository.findByStatus("PENDING"))
                .thenReturn(List.of(application));

        // Act
        List<ApplicationResponseDTO> response =
                applicationService.getApplicationsByStatus("pending");

        // Assert
        assertEquals(1, response.size());
        assertEquals("PENDING", response.get(0).getStatus());

        verify(applicationRepository).findByStatus("PENDING");
    }

    @Test
    @DisplayName("Fail retrieval when application status is invalid")
    void getApplicationsByStatus_InvalidStatus() {

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> applicationService.getApplicationsByStatus("UNKNOWN")
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(applicationRepository);
    }

    @Test
    @DisplayName("Successfully retrieve all pending applications")
    void getPendingApplications_Success() {

        // Arrange
        Application application = createApplication();

        when(applicationRepository.findByStatus("PENDING"))
                .thenReturn(List.of(application));

        // Act
        List<ApplicationResponseDTO> response =
                applicationService.getPendingApplications();

        // Assert
        assertEquals(1, response.size());
        assertEquals("PENDING", response.get(0).getStatus());

        verify(applicationRepository).findByStatus("PENDING");
    }

    // Helper Methods
    private User createUser(Long id, String role) {

        User user = new User();

        user.setUserId(id);
        user.setRole(role);

        return user;
    }

    private Application createApplication() {

        User customer = createUser(1L, "CUSTOMER");

        Application application = new Application(customer);

        application.setApplicationId(1L);
        application.setStatus("PENDING");

        return application;
    }
}