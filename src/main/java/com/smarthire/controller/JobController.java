package com.smarthire.controller;

import com.smarthire.dto.JobRequest;
import com.smarthire.dto.JobResponse;
import com.smarthire.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class JobController {

    @Autowired
    private JobService jobService;

    @GetMapping("/api/jobs")
    public ResponseEntity<List<JobResponse>> getAllJobs(
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String salary) {
        return ResponseEntity.ok(jobService.getAllJobs(technology, experience, industry, location, salary));
    }

    @GetMapping("/api/jobs/{id}")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @GetMapping("/api/company/jobs")
    public ResponseEntity<List<JobResponse>> getCompanyJobs(Authentication auth) {
        return ResponseEntity.ok(jobService.getJobsByCompany(auth.getName()));
    }

    @PostMapping("/api/company/jobs")
    public ResponseEntity<JobResponse> createJob(@RequestBody JobRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request, auth.getName()));
    }

    @PutMapping("/api/company/jobs/{id}")
    public ResponseEntity<JobResponse> updateJob(@PathVariable Long id,
                                                  @RequestBody JobRequest request,
                                                  Authentication auth) {
        return ResponseEntity.ok(jobService.updateJob(id, request, auth.getName()));
    }

    @DeleteMapping("/api/company/jobs/{id}")
    public ResponseEntity<String> deleteJob(@PathVariable Long id, Authentication auth) {
        jobService.deleteJob(id, auth.getName());
        return ResponseEntity.ok("Job deleted.");
    }
}
