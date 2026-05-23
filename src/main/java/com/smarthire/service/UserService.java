package com.smarthire.service;

import com.smarthire.dto.UserProfileResponse;
import com.smarthire.entity.User;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ValidationService validationService;

    public UserProfileResponse getProfile(String email) {
        Optional<User> optional = userRepository.findByEmail(email);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("User not found."); }
        return toResponse(optional.get());
    }

    public UserProfileResponse updateProfile(String email, String name, String highestDegree,
                                              String experience, String previousCompany,
                                              List<String> skills, List<String> certifications) {
        Optional<User> optional = userRepository.findByEmail(email);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("User not found."); }

        if (name != null && !name.isEmpty()) {
            validationService.validateName(name);
        }

        User user = optional.get();
        if (name != null && !name.isEmpty())    user.setName(name.trim());
        if (highestDegree != null)              user.setHighestDegree(highestDegree);
        if (experience != null)                 user.setExperience(experience);
        if (previousCompany != null)            user.setPreviousCompany(previousCompany);
        if (skills != null)                     user.setSkills(skills);
        if (certifications != null)             user.setCertifications(certifications);
        userRepository.save(user);
        return toResponse(user);
    }

    public UserProfileResponse updateResume(String email, MultipartFile resumeFile) throws IOException {
        Optional<User> optional = userRepository.findByEmail(email);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("User not found."); }
        validationService.validateResumeFile(resumeFile);
        User user = optional.get();
        user.setResumeData(resumeFile.getBytes());
        user.setResumeFilename(resumeFile.getOriginalFilename());
        userRepository.save(user);
        return toResponse(user);
    }

    public UserProfileResponse deleteResume(String email) {
        Optional<User> optional = userRepository.findByEmail(email);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("User not found."); }
        User user = optional.get();
        user.setResumeData(null);
        user.setResumeFilename(null);
        userRepository.save(user);
        return toResponse(user);
    }

    public UserProfileResponse uploadProfilePicture(String email, MultipartFile picture) throws IOException {
        Optional<User> optional = userRepository.findByEmail(email);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("User not found."); }
        validationService.validateProfilePicture(picture);
        User user = optional.get();
        user.setProfilePicture(picture.getBytes());
        user.setProfilePictureType(picture.getContentType());
        userRepository.save(user);
        return toResponse(user);
    }

    public UserProfileResponse deleteProfilePicture(String email) {
        Optional<User> optional = userRepository.findByEmail(email);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("User not found."); }
        User user = optional.get();
        user.setProfilePicture(null);
        user.setProfilePictureType(null);
        userRepository.save(user);
        return toResponse(user);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private UserProfileResponse toResponse(User user) {
        UserProfileResponse r = new UserProfileResponse();
        r.setId(user.getId());
        r.setName(user.getName());
        r.setEmail(user.getEmail());
        r.setHighestDegree(user.getHighestDegree());
        r.setExperience(user.getExperience());
        r.setPreviousCompany(user.getPreviousCompany());
        r.setSkills(user.getSkills() != null ? user.getSkills() : new ArrayList<>());
        r.setCertifications(user.getCertifications() != null ? user.getCertifications() : new ArrayList<>());
        r.setHasResume(user.getResumeData() != null);
        r.setResumeFilename(user.getResumeFilename());
        r.setHasProfilePicture(user.getProfilePicture() != null);
        return r;
    }
}
