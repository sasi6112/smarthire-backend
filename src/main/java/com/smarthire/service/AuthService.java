package com.smarthire.service;

import com.smarthire.dto.CompanyRegisterRequest;
import com.smarthire.dto.LoginRequest;
import com.smarthire.dto.LoginResponse;
import com.smarthire.entity.Company;
import com.smarthire.entity.RefreshToken;
import com.smarthire.entity.Role;
import com.smarthire.entity.User;
import com.smarthire.exception.CompanyBlockedException;
import com.smarthire.exception.CompanyNotApprovedException;
import com.smarthire.exception.EmailAlreadyExistsException;
import com.smarthire.exception.InvalidPasswordException;
import com.smarthire.exception.UserNotFoundException;
import com.smarthire.repository.CompanyRepository;
import com.smarthire.repository.RefreshTokenRepository;
import com.smarthire.repository.UserRepository;
import com.smarthire.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ValidationService validationService;

    @Value("${jwt.refresh-expiry}")
    private long refreshExpiry;

    public void registerUser(String name, String email, String password,
                             String highestDegree, String experience,
                             String previousCompany, List<String> skills,
                             List<String> certifications,
                             MultipartFile resumeFile) throws IOException {

        // Manual validation - each throws specific custom exception
        validationService.validateName(name);
        validationService.validateEmail(email);
        validationService.validatePassword(password);
        validationService.validateResumeFile(resumeFile);

        if (userRepository.existsByEmail(email) || companyRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("This email is already registered. Please use another email.");
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(password));
        user.setHighestDegree(highestDegree);
        user.setExperience(experience);
        user.setPreviousCompany(previousCompany);
        user.setRole(Role.ROLE_USER);
        user.setSkills(skills != null ? skills : new ArrayList<>());
        user.setCertifications(certifications != null ? certifications : new ArrayList<>());

        if (resumeFile != null && !resumeFile.isEmpty()) {
            user.setResumeData(resumeFile.getBytes());
            user.setResumeFilename(resumeFile.getOriginalFilename());
        }

        userRepository.save(user);
    }

    public void registerCompany(CompanyRegisterRequest request) {

        // Manual validation for every field
        validationService.validateCompanyName(request.getCompanyName());
        validationService.validateEmail(request.getEmail());
        validationService.validatePassword(request.getPassword());
        validationService.validateRequired(request.getIndustry(), "Industry");
        validationService.validateLocation(request.getLocation());

        if (userRepository.existsByEmail(request.getEmail()) ||
                companyRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("This email is already registered. Please use another email.");
        }

        Company company = new Company();
        company.setCompanyName(request.getCompanyName().trim());
        company.setEmail(request.getEmail().trim().toLowerCase());
        company.setPassword(passwordEncoder.encode(request.getPassword()));
        company.setIndustry(request.getIndustry());
        company.setLocation(request.getLocation().trim());
        company.setWebsite(request.getWebsite());
        company.setApproved(false);
        company.setBlocked(false);
        company.setRole(Role.ROLE_COMPANY);
        companyRepository.save(company);
    }
    
    @Transactional
    public LoginResponse login(LoginRequest request) {

        // Validate login fields
        validationService.validateEmail(request.getEmail());
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new InvalidPasswordException("Password is required.");
        }

        String email    = request.getEmail().trim().toLowerCase();
        String password = request.getPassword();

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new InvalidPasswordException("Incorrect password. Please try again.");
            }
            return buildUserResponse(user);
        }

        Optional<Company> companyOpt = companyRepository.findByEmail(email);
        if (companyOpt.isPresent()) {
            Company company = companyOpt.get();
            if (!passwordEncoder.matches(password, company.getPassword())) {
                throw new InvalidPasswordException("Incorrect password. Please try again.");
            }
            if (company.isBlocked()) {
                throw new CompanyBlockedException("Your account is blocked by admin. Please contact support.");
            }
            if (!company.isApproved()) {
                throw new CompanyNotApprovedException("Your company is pending admin approval.");
            }
            return buildCompanyResponse(company);
        }

        throw new UserNotFoundException("No account found with this email address.");
    }

    public LoginResponse refreshToken(String tokenValue) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(tokenValue);
        if (tokenOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid refresh token. Please login again.");
        }
        RefreshToken refreshToken = tokenOpt.get();
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new IllegalArgumentException("Session expired. Please login again.");
        }

        String email = refreshToken.getEmail();

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            LoginResponse response = new LoginResponse();
            response.setAccessToken(jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name()));
            response.setRefreshToken(tokenValue);
            return response;
        }

        Optional<Company> companyOpt = companyRepository.findByEmail(email);
        if (companyOpt.isPresent()) {
            Company company = companyOpt.get();
            if (company.isBlocked()) {
                refreshTokenRepository.delete(refreshToken);
                throw new IllegalArgumentException("Account blocked. Please contact support.");
            }
            LoginResponse response = new LoginResponse();
            response.setAccessToken(jwtUtil.generateAccessToken(company.getEmail(), company.getRole().name()));
            response.setRefreshToken(tokenValue);
            return response;
        }

        throw new UserNotFoundException("Account not found.");
    }

    private LoginResponse buildUserResponse(User user) {
        String accessToken  = jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());
        String refreshToken = saveRefreshToken(user.getEmail());
        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        return response;
    }

    private LoginResponse buildCompanyResponse(Company company) {
        String accessToken  = jwtUtil.generateAccessToken(company.getEmail(), company.getRole().name());
        String refreshToken = saveRefreshToken(company.getEmail());
        LoginResponse response = new LoginResponse();
        response.setId(company.getId());
        response.setCompanyName(company.getCompanyName());
        response.setEmail(company.getEmail());
        response.setRole(company.getRole().name());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        return response;
    }

    private String saveRefreshToken(String email) {
        refreshTokenRepository.deleteByEmail(email);
        RefreshToken rt = new RefreshToken();
        rt.setToken(UUID.randomUUID().toString());
        rt.setEmail(email);
        rt.setExpiryDate(LocalDateTime.now().plusSeconds(refreshExpiry / 1000));
        refreshTokenRepository.save(rt);
        return rt.getToken();
    }
}
