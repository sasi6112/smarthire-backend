package com.smarthire.dto;
import java.util.List;
public class UserProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String highestDegree;
    private String experience;
    private String previousCompany;
    private List<String> skills;
    private List<String> certifications;
    private boolean hasResume;
    private String resumeFilename;
    private boolean hasProfilePicture;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getHighestDegree() { return highestDegree; }
    public void setHighestDegree(String d) { this.highestDegree = d; }
    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
    public String getPreviousCompany() { return previousCompany; }
    public void setPreviousCompany(String previousCompany) { this.previousCompany = previousCompany; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public List<String> getCertifications() { return certifications; }
    public void setCertifications(List<String> certifications) { this.certifications = certifications; }
    public boolean isHasResume() { return hasResume; }
    public void setHasResume(boolean hasResume) { this.hasResume = hasResume; }
    public String getResumeFilename() { return resumeFilename; }
    public void setResumeFilename(String resumeFilename) { this.resumeFilename = resumeFilename; }
    public boolean isHasProfilePicture() { return hasProfilePicture; }
    public void setHasProfilePicture(boolean hasProfilePicture) { this.hasProfilePicture = hasProfilePicture; }
}
