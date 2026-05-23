package com.smarthire.controller;

import com.smarthire.dto.ApplicationResponse;
import com.smarthire.dto.ApplicationStatusRequest;
import com.smarthire.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @PostMapping("/api/user/apply/{jobId}")
    public ResponseEntity<ApplicationResponse> applyForJob(@PathVariable Long jobId, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.applyForJob(jobId, auth.getName()));
    }

    @GetMapping("/api/user/applications")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(Authentication auth) {
        return ResponseEntity.ok(applicationService.getMyApplications(auth.getName()));
    }

    @GetMapping("/api/company/jobs/{jobId}/applicants")
    public ResponseEntity<List<ApplicationResponse>> getApplicants(@PathVariable Long jobId,
                                                                    Authentication auth) {
        return ResponseEntity.ok(applicationService.getApplicantsForJob(jobId, auth.getName()));
    }

    @PutMapping("/api/company/applications/{id}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(@PathVariable Long id,
                                                             @RequestBody ApplicationStatusRequest request,
                                                             Authentication auth) {
        return ResponseEntity.ok(applicationService.updateStatus(id, request.getStatus(), auth.getName()));
    }
}
