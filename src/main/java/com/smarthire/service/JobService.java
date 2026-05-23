package com.smarthire.service;

import com.smarthire.dto.JobRequest;
import com.smarthire.dto.JobResponse;
import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CompanyRepository;
import com.smarthire.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private ValidationService validationService;

    public List<JobResponse> getAllJobs(String technology, String experience,
                                        String industry, String location, String salary) {
        Double minSalary = null;
        Double maxSalary = null;
        if (salary != null && !salary.isEmpty() && salary.contains("-")) {
            try {
                String[] parts = salary.split("-");
                minSalary = Double.parseDouble(parts[0].trim());
                maxSalary = Double.parseDouble(parts[1].trim());
            } catch (Exception e) { /* ignore bad format */ }
        }
        String tech = blank(technology) ? null : technology;
        String exp  = blank(experience)  ? null : experience;
        String ind  = blank(industry)    ? null : industry;
        String loc  = blank(location)    ? null : location;
        List<Job> jobs = jobRepository.searchJobs(tech, exp, ind, loc, minSalary, maxSalary);
        List<JobResponse> list = new ArrayList<>();
        for (Job job : jobs) { list.add(toResponse(job)); }
        return list;
    }

    public JobResponse getJobById(Long jobId) {
        Optional<Job> optional = jobRepository.findById(jobId);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("Job not found: " + jobId); }
        return toResponse(optional.get());
    }

    public List<JobResponse> getJobsByCompany(String companyEmail) {
        Optional<Company> optional = companyRepository.findByEmail(companyEmail);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("Company not found."); }
        List<Job> jobs = jobRepository.findByCompany(optional.get());
        List<JobResponse> list = new ArrayList<>();
        for (Job job : jobs) { list.add(toResponse(job)); }
        return list;
    }

    public JobResponse createJob(JobRequest request, String companyEmail) {
        // Manual validation for each job field
        validationService.validateJobTitle(request.getTitle());
        validationService.validateLocation(request.getLocation());
        validationService.validateSalary(request.getSalary());
        validationService.validateRequired(request.getTechnology(), "Technology");
        validationService.validateRequired(request.getExperience(), "Experience");
        validationService.validateRequired(request.getIndustry(), "Industry");

        Optional<Company> optional = companyRepository.findByEmail(companyEmail);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("Company not found."); }

        Job job = new Job();
        job.setTitle(request.getTitle().trim());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation().trim());
        job.setSalary(request.getSalary());
        job.setExperience(request.getExperience());
        job.setTechnology(request.getTechnology());
        job.setIndustry(request.getIndustry());
        job.setOpenings(request.getOpenings() != null ? request.getOpenings() : 1);
        job.setCreatedAt(LocalDateTime.now());
        job.setCompany(optional.get());
        return toResponse(jobRepository.save(job));
    }

    public JobResponse updateJob(Long jobId, JobRequest request, String companyEmail) {
        validationService.validateJobTitle(request.getTitle());
        validationService.validateLocation(request.getLocation());
        validationService.validateSalary(request.getSalary());

        Optional<Job> optional = jobRepository.findById(jobId);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("Job not found: " + jobId); }
        Job job = optional.get();
        if (!job.getCompany().getEmail().equals(companyEmail)) {
            throw new IllegalArgumentException("You are not allowed to edit this job.");
        }
        job.setTitle(request.getTitle().trim());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation().trim());
        job.setSalary(request.getSalary());
        job.setExperience(request.getExperience());
        job.setTechnology(request.getTechnology());
        job.setIndustry(request.getIndustry());
        if (request.getOpenings() != null) { job.setOpenings(request.getOpenings()); }
        return toResponse(jobRepository.save(job));
    }

    public void deleteJob(Long jobId, String companyEmail) {
        Optional<Job> optional = jobRepository.findById(jobId);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("Job not found: " + jobId); }
        Job job = optional.get();
        if (!job.getCompany().getEmail().equals(companyEmail)) {
            throw new IllegalArgumentException("You are not allowed to delete this job.");
        }
        jobRepository.delete(job);
    }

    public List<JobResponse> getAllJobsForAdmin() {
        List<Job> jobs = jobRepository.findAll();
        List<JobResponse> list = new ArrayList<>();
        for (Job job : jobs) { list.add(toResponse(job)); }
        return list;
    }

    public JobResponse toResponse(Job job) {
        JobResponse r = new JobResponse();
        r.setId(job.getId());
        r.setTitle(job.getTitle());
        r.setDescription(job.getDescription());
        r.setLocation(job.getLocation());
        r.setSalary(job.getSalary());
        r.setExperience(job.getExperience());
        r.setTechnology(job.getTechnology());
        r.setIndustry(job.getIndustry());
        r.setOpenings(job.getOpenings());
        r.setCreatedAt(job.getCreatedAt());
        r.setCompanyId(job.getCompany().getId());
        r.setCompanyName(job.getCompany().getCompanyName());
        return r;
    }

    private boolean blank(String v) { return v == null || v.isEmpty() || v.equals("All"); }
}
