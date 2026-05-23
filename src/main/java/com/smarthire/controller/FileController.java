package com.smarthire.controller;

import com.smarthire.entity.Application;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private ApplicationRepository applicationRepository;

    @GetMapping("/resume/{applicationId}")
    public ResponseEntity<byte[]> downloadResume(@PathVariable Long applicationId) {
        Optional<Application> optional = applicationRepository.findById(applicationId);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("Application not found."); }
        Application app = optional.get();
        if (app.getResumeData() == null) return ResponseEntity.notFound().build();
        String filename = app.getResumeFilename() != null ? app.getResumeFilename() : "resume.pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(app.getResumeData());
    }
}
