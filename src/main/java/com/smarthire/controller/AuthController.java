package com.smarthire.controller;

import com.smarthire.dto.CompanyRegisterRequest;
import com.smarthire.dto.LoginRequest;
import com.smarthire.dto.LoginResponse;
import com.smarthire.dto.RefreshTokenRequest;
import com.smarthire.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register/user")
    public ResponseEntity<String> registerUser(
            @RequestParam("name")                            String name,
            @RequestParam("email")                           String email,
            @RequestParam("password")                        String password,
            @RequestParam(value = "highestDegree",  required = false) String highestDegree,
            @RequestParam(value = "experience",     required = false) String experience,
            @RequestParam(value = "previousCompany",required = false) String previousCompany,
            @RequestParam(value = "skills",         required = false) List<String> skills,
            @RequestParam(value = "certifications", required = false) List<String> certifications,
            @RequestParam(value = "resume",         required = false) MultipartFile resume
    ) throws IOException {
        authService.registerUser(name, email, password, highestDegree, experience,
                previousCompany, skills, certifications, resume);
        return ResponseEntity.status(HttpStatus.CREATED).body("Registration successful!");
    }

    @PostMapping("/register/company")
    public ResponseEntity<String> registerCompany(@RequestBody CompanyRegisterRequest request) {
        authService.registerCompany(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Company registered. Please wait for admin approval.");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }
}
