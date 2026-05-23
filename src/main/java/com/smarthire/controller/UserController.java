package com.smarthire.controller;

import com.smarthire.dto.UserProfileResponse;
import com.smarthire.entity.User;
import com.smarthire.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(Authentication auth) {
        return ResponseEntity.ok(userService.getProfile(auth.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String highestDegree,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String previousCompany,
            @RequestParam(required = false) List<String> skills,
            @RequestParam(required = false) List<String> certifications,
            Authentication auth) {
        return ResponseEntity.ok(userService.updateProfile(
                auth.getName(), name, highestDegree,
                experience, previousCompany, skills, certifications));
    }

    @PutMapping("/profile/resume")
    public ResponseEntity<UserProfileResponse> updateResume(
            @RequestParam("resume") MultipartFile resume,
            Authentication auth) throws IOException {
        return ResponseEntity.ok(userService.updateResume(auth.getName(), resume));
    }

    @DeleteMapping("/profile/resume")
    public ResponseEntity<UserProfileResponse> deleteResume(Authentication auth) {
        return ResponseEntity.ok(userService.deleteResume(auth.getName()));
    }

    @GetMapping("/profile/resume-view")
    public ResponseEntity<byte[]> viewResume(Authentication auth) {
        User user = userService.getUserByEmail(auth.getName());
        if (user.getResumeData() == null) return ResponseEntity.notFound().build();
        String filename = user.getResumeFilename() != null ? user.getResumeFilename() : "resume.pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(user.getResumeData());
    }

    @PutMapping("/profile/picture")
    public ResponseEntity<UserProfileResponse> uploadPicture(
            @RequestParam("picture") MultipartFile picture,
            Authentication auth) throws IOException {
        return ResponseEntity.ok(userService.uploadProfilePicture(auth.getName(), picture));
    }

    @DeleteMapping("/profile/picture")
    public ResponseEntity<UserProfileResponse> deletePicture(Authentication auth) {
        return ResponseEntity.ok(userService.deleteProfilePicture(auth.getName()));
    }

    @GetMapping("/profile/picture")
    public ResponseEntity<byte[]> getProfilePicture(Authentication auth) {
        User user = userService.getUserByEmail(auth.getName());
        if (user.getProfilePicture() == null) return ResponseEntity.notFound().build();
        String type = user.getProfilePictureType() != null
                ? user.getProfilePictureType() : "image/jpeg";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(type))
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(user.getProfilePicture());
    }
}
