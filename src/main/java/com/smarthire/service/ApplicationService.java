package com.smarthire.service;

import com.smarthire.dto.ApplicationResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Job;
import com.smarthire.entity.User;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    public ApplicationResponse applyForJob(Long jobId, String userEmail) {
        Optional<User> userOpt = userRepository.findByEmail(userEmail);
        if (userOpt.isEmpty()) { throw new ResourceNotFoundException("User not found."); }
        Optional<Job> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isEmpty()) { throw new ResourceNotFoundException("Job not found: " + jobId); }

        User user = userOpt.get();
        Job  job  = jobOpt.get();

        if (applicationRepository.existsByUserAndJob(user, job)) {
            throw new IllegalArgumentException("You have already applied for this job.");
        }

        Application app = new Application();
        app.setUser(user);
        app.setJob(job);
        app.setStatus(ApplicationStatus.PENDING);
        app.setResumeData(user.getResumeData());
        app.setResumeFilename(user.getResumeFilename());
        return toUserResponse(applicationRepository.save(app));
    }

    public List<ApplicationResponse> getMyApplications(String userEmail) {
        Optional<User> userOpt = userRepository.findByEmail(userEmail);
        if (userOpt.isEmpty()) { throw new ResourceNotFoundException("User not found."); }
        List<Application> apps = applicationRepository.findByUser(userOpt.get());
        List<ApplicationResponse> list = new ArrayList<>();
        for (Application app : apps) { list.add(toUserResponse(app)); }
        return list;
    }

    public List<ApplicationResponse> getApplicantsForJob(Long jobId, String companyEmail) {
        Optional<Job> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isEmpty()) { throw new ResourceNotFoundException("Job not found: " + jobId); }
        Job job = jobOpt.get();
        if (!job.getCompany().getEmail().equals(companyEmail)) {
            throw new IllegalArgumentException("You are not allowed to view applicants for this job.");
        }
        List<Application> apps = applicationRepository.findByJob(job);
        List<ApplicationResponse> list = new ArrayList<>();
        for (Application app : apps) { list.add(toCompanyResponse(app)); }
        return list;
    }

    public ApplicationResponse updateStatus(Long appId, String status, String companyEmail) {
        Optional<Application> appOpt = applicationRepository.findById(appId);
        if (appOpt.isEmpty()) { throw new ResourceNotFoundException("Application not found: " + appId); }
        Application app = appOpt.get();
        if (!app.getJob().getCompany().getEmail().equals(companyEmail)) {
            throw new IllegalArgumentException("You are not allowed to update this application.");
        }
        if (status.equalsIgnoreCase("SHORTLISTED"))     app.setStatus(ApplicationStatus.SHORTLISTED);
        else if (status.equalsIgnoreCase("REJECTED"))   app.setStatus(ApplicationStatus.REJECTED);
        else if (status.equalsIgnoreCase("PENDING"))    app.setStatus(ApplicationStatus.PENDING);
        else throw new IllegalArgumentException("Invalid status. Use: PENDING, SHORTLISTED, REJECTED");
        return toCompanyResponse(applicationRepository.save(app));
    }

    private ApplicationResponse toUserResponse(Application app) {
        ApplicationResponse r = new ApplicationResponse();
        r.setId(app.getId());
        r.setJobId(app.getJob().getId());
        r.setJobTitle(app.getJob().getTitle());
        r.setCompanyName(app.getJob().getCompany().getCompanyName());
        r.setLocation(app.getJob().getLocation());
        r.setSalary(app.getJob().getSalary());
        r.setTechnology(app.getJob().getTechnology());
        r.setStatus(app.getStatus().name());
        r.setAppliedAt(app.getAppliedAt());
        r.setHasResume(app.getResumeData() != null);
        r.setResumeFilename(app.getResumeFilename());
        return r;
    }

    private ApplicationResponse toCompanyResponse(Application app) {
        User user = app.getUser();
        ApplicationResponse r = new ApplicationResponse();
        r.setId(app.getId());
        r.setJobId(app.getJob().getId());
        r.setJobTitle(app.getJob().getTitle());
        r.setStatus(app.getStatus().name());
        r.setAppliedAt(app.getAppliedAt());
        r.setHasResume(app.getResumeData() != null);
        r.setResumeFilename(app.getResumeFilename());
        r.setUserName(user.getName());
        r.setUserEmail(user.getEmail());
        r.setUserExperience(user.getExperience());
        r.setPreviousCompany(user.getPreviousCompany());
        r.setHighestDegree(user.getHighestDegree());
        r.setSkills(user.getSkills());
        r.setCertifications(user.getCertifications());
        return r;
    }
}
