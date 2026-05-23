package com.smarthire.service;

import com.smarthire.exception.InvalidCompanyNameException;
import com.smarthire.exception.InvalidEmailException;
import com.smarthire.exception.InvalidFileException;
import com.smarthire.exception.InvalidJobTitleException;
import com.smarthire.exception.InvalidLocationException;
import com.smarthire.exception.InvalidNameException;
import com.smarthire.exception.InvalidPasswordException;
import com.smarthire.exception.InvalidSalaryException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// ValidationService - all manual validation logic in one place
// No annotation-based validation used anywhere
// Each method throws a specific custom exception with a clear message

@Service
public class ValidationService {

    // Valid email domains - add more as needed
    private static final String[] VALID_DOMAINS = {
        "gmail.com", "yahoo.com", "outlook.com", "hotmail.com",
        "icloud.com", "rediffmail.com", "ymail.com",
        "company.com", "org", "co.in", "net", "edu"
    };

    // ============================================================
    // VALIDATE EMAIL
    // Rules:
    // 1. Must not be null or empty
    // 2. Must contain exactly one @ symbol
    // 3. Must have something before @
    // 4. Must have a valid domain after @
    // 5. Domain must contain a dot
    // ============================================================
    public void validateEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new InvalidEmailException("Email is required.");
        }

        email = email.trim();

        // Must contain @
        if (!email.contains("@")) {
            throw new InvalidEmailException("Email must contain @ symbol. Example: john@gmail.com");
        }

        // Must have exactly one @
        if (email.indexOf("@") != email.lastIndexOf("@")) {
            throw new InvalidEmailException("Email must contain only one @ symbol.");
        }

        String[] parts = email.split("@");

        // Must have text before @
        if (parts[0].isEmpty()) {
            throw new InvalidEmailException("Email must have a username before @. Example: john@gmail.com");
        }

        // Must have domain after @
        if (parts.length < 2 || parts[1].isEmpty()) {
            throw new InvalidEmailException("Email must have a domain after @. Example: john@gmail.com");
        }

        String domain = parts[1];

        // Domain must have a dot
        if (!domain.contains(".")) {
            throw new InvalidEmailException("Email domain must contain a dot. Example: john@gmail.com");
        }

        // Domain must not start or end with dot
        if (domain.startsWith(".") || domain.endsWith(".")) {
            throw new InvalidEmailException("Email domain is not valid. Example: john@gmail.com");
        }

        // Check against valid domains
        boolean validDomain = false;
        for (String validDom : VALID_DOMAINS) {
            if (domain.toLowerCase().equals(validDom) || domain.toLowerCase().endsWith("." + validDom)) {
                validDomain = true;
                break;
            }
        }

        if (!validDomain) {
            throw new InvalidEmailException(
                "Email domain '" + domain + "' is not accepted. " +
                "Please use gmail.com, yahoo.com, outlook.com, hotmail.com, or your company email."
            );
        }

        // Username must only contain letters, numbers, dots, underscores, hyphens
        String username = parts[0];
        for (char c : username.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && c != '.' && c != '_' && c != '-') {
                throw new InvalidEmailException(
                    "Email username can only contain letters, numbers, dots, underscores, and hyphens."
                );
            }
        }
    }

    // ============================================================
    // VALIDATE PASSWORD
    // Rules:
    // 1. Must not be null or empty
    // 2. Minimum 8 characters
    // 3. Must have at least one uppercase letter (A-Z)
    // 4. Must have at least one lowercase letter (a-z)
    // 5. Must have at least one digit (0-9)
    // 6. Must have at least one special character
    // ============================================================
    public void validatePassword(String password) {

        if (password == null || password.trim().isEmpty()) {
            throw new InvalidPasswordException("Password is required.");
        }

        if (password.length() < 8) {
            throw new InvalidPasswordException(
                "Password must be at least 8 characters long."
            );
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit     = false;
        boolean hasSpecial   = false;

        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?";

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c))              hasUppercase = true;
            else if (Character.isLowerCase(c))         hasLowercase = true;
            else if (Character.isDigit(c))             hasDigit     = true;
            else if (specialChars.indexOf(c) >= 0)     hasSpecial   = true;
        }

        if (!hasUppercase) {
            throw new InvalidPasswordException(
                "Password must contain at least one uppercase letter (A-Z)."
            );
        }
        if (!hasLowercase) {
            throw new InvalidPasswordException(
                "Password must contain at least one lowercase letter (a-z)."
            );
        }
        if (!hasDigit) {
            throw new InvalidPasswordException(
                "Password must contain at least one number (0-9)."
            );
        }
        if (!hasSpecial) {
            throw new InvalidPasswordException(
                "Password must contain at least one special character (!@#$%^&* etc.)."
            );
        }
    }

    // ============================================================
    // VALIDATE NAME (user full name)
    // Rules:
    // 1. Must not be null or empty
    // 2. Minimum 2 characters
    // 3. Maximum 100 characters
    // 4. Only letters and spaces allowed
    // ============================================================
    public void validateName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidNameException("Full name is required.");
        }

        name = name.trim();

        if (name.length() < 2) {
            throw new InvalidNameException("Name must be at least 2 characters.");
        }

        if (name.length() > 100) {
            throw new InvalidNameException("Name must be less than 100 characters.");
        }

        for (char c : name.toCharArray()) {
            if (!Character.isLetter(c) && c != ' ') {
                throw new InvalidNameException(
                    "Name can only contain letters and spaces. No numbers or special characters."
                );
            }
        }
    }

    // ============================================================
    // VALIDATE COMPANY NAME
    // Rules:
    // 1. Must not be null or empty
    // 2. Minimum 2 characters
    // 3. Maximum 100 characters
    // 4. Letters, numbers, spaces, and basic punctuation allowed
    // ============================================================
    public void validateCompanyName(String companyName) {

        if (companyName == null || companyName.trim().isEmpty()) {
            throw new InvalidCompanyNameException("Company name is required.");
        }

        companyName = companyName.trim();

        if (companyName.length() < 2) {
            throw new InvalidCompanyNameException("Company name must be at least 2 characters.");
        }

        if (companyName.length() > 100) {
            throw new InvalidCompanyNameException("Company name must be less than 100 characters.");
        }

        for (char c : companyName.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && c != ' ' && c != '.' && c != '&' && c != '-' && c != '_') {
                throw new InvalidCompanyNameException(
                    "Company name can only contain letters, numbers, spaces, dots, &, and hyphens."
                );
            }
        }
    }

    // ============================================================
    // VALIDATE JOB TITLE
    // Rules:
    // 1. Must not be null or empty
    // 2. Minimum 3 characters
    // 3. Maximum 100 characters
    // ============================================================
    public void validateJobTitle(String title) {

        if (title == null || title.trim().isEmpty()) {
            throw new InvalidJobTitleException("Job title is required.");
        }

        if (title.trim().length() < 3) {
            throw new InvalidJobTitleException("Job title must be at least 3 characters.");
        }

        if (title.trim().length() > 100) {
            throw new InvalidJobTitleException("Job title must be less than 100 characters.");
        }
    }

    // ============================================================
    // VALIDATE SALARY
    // Rules:
    // 1. Must not be null
    // 2. Must be a positive number
    // 3. Must be at least 10000 (10K minimum)
    // 4. Must not exceed 100000000 (10 crore maximum)
    // ============================================================
    public void validateSalary(Double salary) {

        if (salary == null) {
            throw new InvalidSalaryException("Salary is required.");
        }

        if (salary <= 0) {
            throw new InvalidSalaryException("Salary must be a positive number.");
        }

        if (salary < 10000) {
            throw new InvalidSalaryException("Salary must be at least ₹10,000.");
        }

        if (salary > 100000000) {
            throw new InvalidSalaryException("Salary cannot exceed ₹10,00,00,000.");
        }
    }

    // ============================================================
    // VALIDATE LOCATION
    // Rules:
    // 1. Must not be null or empty
    // 2. Minimum 2 characters
    // 3. Maximum 100 characters
    // ============================================================
    public void validateLocation(String location) {

        if (location == null || location.trim().isEmpty()) {
            throw new InvalidLocationException("Location is required.");
        }

        if (location.trim().length() < 2) {
            throw new InvalidLocationException("Location must be at least 2 characters.");
        }

        if (location.trim().length() > 100) {
            throw new InvalidLocationException("Location must be less than 100 characters.");
        }
    }

    // ============================================================
    // VALIDATE RESUME FILE
    // Rules:
    // 1. Must be PDF
    // 2. Must be under 5MB
    // ============================================================
    public void validateResumeFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            // Resume is optional - do not throw
            return;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new InvalidFileException("Resume must be a PDF file only.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new InvalidFileException("Resume file size must be under 5MB.");
        }
    }

    // ============================================================
    // VALIDATE PROFILE PICTURE
    // Rules:
    // 1. Must be JPG or PNG
    // 2. Must be under 2MB
    // ============================================================
    public void validateProfilePicture(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Please select an image file.");
        }

        String contentType = file.getContentType();
        if (contentType == null ||
            (!contentType.equals("image/jpeg") &&
             !contentType.equals("image/png") &&
             !contentType.equals("image/jpg"))) {
            throw new InvalidFileException("Profile picture must be JPG or PNG format only.");
        }

        if (file.getSize() > 2 * 1024 * 1024) {
            throw new InvalidFileException("Profile picture must be under 2MB.");
        }
    }

    // ============================================================
    // VALIDATE REQUIRED STRING FIELD (generic helper)
    // ============================================================
    public void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }
}
