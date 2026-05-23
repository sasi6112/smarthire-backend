package com.smarthire.controller;

import com.smarthire.dto.CompanyResponse;
import com.smarthire.dto.JobResponse;
import com.smarthire.service.AdminService;
import com.smarthire.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JobService jobService;

    @GetMapping("/companies/pending")
    public ResponseEntity<List<CompanyResponse>> getPendingCompanies() {
        return ResponseEntity.ok(adminService.getPendingCompanies());
    }

    @GetMapping("/companies")
    public ResponseEntity<List<CompanyResponse>> getAllCompanies() {
        return ResponseEntity.ok(adminService.getAllCompanies());
    }

    @PutMapping("/companies/{id}/approve")
    public ResponseEntity<CompanyResponse> approveCompany(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.approveCompany(id));
    }

    @PutMapping("/companies/{id}/reject")
    public ResponseEntity<String> rejectCompany(@PathVariable Long id) {
        adminService.rejectCompany(id);
        return ResponseEntity.ok("Company rejected.");
    }

    @PutMapping("/companies/{id}/block")
    public ResponseEntity<CompanyResponse> blockCompany(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.blockCompany(id));
    }

    @PutMapping("/companies/{id}/unblock")
    public ResponseEntity<CompanyResponse> unblockCompany(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.unblockCompany(id));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobsForAdmin());
    }
}
