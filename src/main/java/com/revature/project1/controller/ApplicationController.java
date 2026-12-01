
package com.revature.project1.controller;

import com.revature.project1.controller.dto.ApplicationRequestDTO;
import com.revature.project1.controller.dto.ApplicationResponseDTO;
import com.revature.project1.service.ApplicationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    // Constructor Injection
    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Create Application
    @PostMapping
    public ResponseEntity<ApplicationResponseDTO> handleCreateApplication(@RequestBody ApplicationRequestDTO request) {
        ApplicationResponseDTO response = applicationService.createApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // View All Applications
    @GetMapping
    public ResponseEntity<List<ApplicationResponseDTO>> handleViewAllApplications() {
        List<ApplicationResponseDTO> response = applicationService.getAllApplications();
        return ResponseEntity.ok(response);
    }

    // View Application By ID
    @GetMapping("/{applicationId}")
    public ResponseEntity<ApplicationResponseDTO> handleViewApplicationById(@PathVariable Long applicationId) {
        ApplicationResponseDTO response = applicationService.getApplicationById(applicationId);
        return ResponseEntity.ok(response);
    }

    // View Applications By User ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ApplicationResponseDTO>>
    handleViewApplicationsByUserId(@PathVariable Long userId) {
        List<ApplicationResponseDTO> response = applicationService.getApplicationsByUserId(userId);
        return ResponseEntity.ok(response);
    }

    // View Applications By Employee ID

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<ApplicationResponseDTO>> handleViewApplicationsByEmployeeId(@PathVariable Long employeeId) {
        List<ApplicationResponseDTO> response = applicationService.getApplicationsByEmployeeId(employeeId);
        return ResponseEntity.ok(response);
    }

    // View Applications By Status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ApplicationResponseDTO>> handleViewApplicationsByStatus(@PathVariable String status) {
        List<ApplicationResponseDTO> response = applicationService.getApplicationsByStatus(status);
        return ResponseEntity.ok(response);
    }

    // View Pending Applications
    @GetMapping("/pending")
    public ResponseEntity<List<ApplicationResponseDTO>> handleViewPendingApplications() {
        List<ApplicationResponseDTO> response = applicationService.getPendingApplications();
        return ResponseEntity.ok(response);
    }

    // Approve Application
    @PatchMapping("/{applicationId}/approve")
    public ResponseEntity<ApplicationResponseDTO> handleApproveApplication(@PathVariable Long applicationId, @RequestBody ApplicationRequestDTO request) {
        ApplicationResponseDTO response = applicationService.approveApplication(applicationId, request.getEmployeeId());
        return ResponseEntity.ok(response);
    }

    // Deny Application
    @PatchMapping("/{applicationId}/deny")
    public ResponseEntity<ApplicationResponseDTO> handleDenyApplication(@PathVariable Long applicationId, @RequestBody ApplicationRequestDTO request) {
        ApplicationResponseDTO response = applicationService.denyApplication(applicationId, request.getEmployeeId());
        return ResponseEntity.ok(response);
    }
}
