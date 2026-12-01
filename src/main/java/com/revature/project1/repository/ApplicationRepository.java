package com.revature.project1.repository;

import com.revature.project1.repository.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // Find applications submitted by a specific user
    List<Application> findByUserUserId(Long userId);
    // Find applications reviewed by a specific employee
    List<Application> findByEmployeeUserId(Long employeeId);
    // Find applications by status
    List<Application> findByStatus(String status);
}