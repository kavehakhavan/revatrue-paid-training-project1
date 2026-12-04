package com.revature.project1.service;

import com.revature.project1.controller.dto.ApplicationRequestDTO;
import com.revature.project1.controller.dto.ApplicationResponseDTO;
import com.revature.project1.controller.dto.AccountRequestDTO;
import com.revature.project1.controller.dto.AccountResponseDTO;

import com.revature.project1.repository.ApplicationRepository;
import com.revature.project1.repository.UserRepository;
import com.revature.project1.repository.entity.Application;
import com.revature.project1.repository.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final AccountService accountService;
    private final AccountOwnerService accountOwnerService;

    // Constructor Injection
    public ApplicationService(
            ApplicationRepository applicationRepository,
            UserRepository userRepository,
            AccountService accountService,
            AccountOwnerService accountOwnerService) {

        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.accountService = accountService;
        this.accountOwnerService = accountOwnerService;
    }

    // Create Application
    public ApplicationResponseDTO createApplication(
            ApplicationRequestDTO request) {

        if (request.getUserId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User ID is required"
            );
        }

        User user = findUserEntity(request.getUserId());

        if (!"CUSTOMER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only customers can submit applications"
            );
        }

        Application application = new Application(user);
        application.setStatus("PENDING");
        application.setEmployee(null);

        Application savedApplication =
                applicationRepository.save(application);

        return convertToResponseDTO(savedApplication);
    }

    // View All Applications
    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getAllApplications() {

        return applicationRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // View Application By ID
    @Transactional(readOnly = true)
    public ApplicationResponseDTO getApplicationById(
            Long applicationId) {

        Application application =
                findApplicationEntity(applicationId);

        return convertToResponseDTO(application);
    }

    // View Applications By User ID
    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getApplicationsByUserId(
            Long userId) {

        findUserEntity(userId);

        return applicationRepository.findByUserUserId(userId)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // View Applications By Employee ID
    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getApplicationsByEmployeeId(
            Long employeeId) {

        findUserEntity(employeeId);

        return applicationRepository.findByEmployeeUserId(employeeId)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // View Applications By Status
    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getApplicationsByStatus(
            String status) {

        String validatedStatus = validateStatus(status);

        return applicationRepository.findByStatus(validatedStatus)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // View Pending Applications
    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getPendingApplications() {

        return applicationRepository.findByStatus("PENDING")
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Approve Application
    public ApplicationResponseDTO approveApplication(
            Long applicationId, Long employeeId) {

        return reviewApplication(
                applicationId, employeeId, "APPROVED"
        );
    }

    // Deny Application
    public ApplicationResponseDTO denyApplication(
            Long applicationId, Long employeeId) {

        return reviewApplication(
                applicationId, employeeId, "DENIED"
        );
    }

    // Shared Application Review Logic
    private ApplicationResponseDTO reviewApplication(
            Long applicationId, Long employeeId, String status) {

        if (employeeId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Employee ID is required"
            );
        }

        Application application =
                findApplicationEntity(applicationId);

        User employee = findUserEntity(employeeId);

        // Validate Employee Role
        if (!"EMPLOYEE".equals(employee.getRole()) &&
                !"ADMIN".equals(employee.getRole())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only employees or admins can review applications"
            );
        }

        // Validate Current Application Status
        if (!"PENDING".equals(application.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Application has already been reviewed"
            );
        }

        // Create a bank account only if approved
        if ("APPROVED".equals(status)) {

            Long customerId =
                    application.getUser().getUserId();

            // Create account request with zero balance
            AccountRequestDTO accountRequest =
                    new AccountRequestDTO(
                            List.of(customerId),
                            BigDecimal.ZERO
                    );

            // Create the bank account
            AccountResponseDTO newAccount =
                    accountService.addAccount(accountRequest);

            // Assign ownership to the customer
            accountOwnerService.createAccountOwner(
                    newAccount.getAccountId(),
                    customerId
            );
        }

        // Update Application Status
        application.setStatus(status);
        application.setEmployee(employee);

        Application updatedApplication =
                applicationRepository.save(application);

        return convertToResponseDTO(updatedApplication);
    }

    // Helper: Find Application Entity
    private Application findApplicationEntity(
            Long applicationId) {

        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found with ID: "
                                + applicationId
                ));
    }

    // Helper: Find User Entity
    private User findUserEntity(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + userId
                ));
    }

    // Helper: Validate Application Status
    private String validateStatus(String status) {

        if (status == null || status.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application status is required"
            );
        }

        String normalizedStatus =
                status.trim().toUpperCase(Locale.ROOT);

        if (!normalizedStatus.equals("PENDING") &&
                !normalizedStatus.equals("APPROVED") &&
                !normalizedStatus.equals("DENIED")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid application status"
            );
        }

        return normalizedStatus;
    }

    // Helper: Convert Entity to Response DTO
    private ApplicationResponseDTO convertToResponseDTO(
            Application application) {

        Long employeeId = null;

        if (application.getEmployee() != null) {
            employeeId =
                    application.getEmployee().getUserId();
        }

        String applicationTimestamp = null;

        if (application.getTimeStamp() != null) {
            applicationTimestamp =
                    application.getTimeStamp().toString();
        }

        return new ApplicationResponseDTO(
                application.getApplicationId(),
                application.getUser().getUserId(),
                application.getStatus(),
                employeeId,
                applicationTimestamp
        );
    }
}