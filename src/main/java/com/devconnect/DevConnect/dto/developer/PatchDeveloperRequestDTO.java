package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Partial update (PATCH) DTO for Developer.
 * Omitted fields remain unchanged.
 * Explicit null on optional fields (linkedInURL, gitHubURL) clears them to null;
 * explicit null on skills clears the skill list;
 * explicit null on required non-null fields (name, email, phoneNumber, bio) is ignored.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private List<String> skills;

    @JsonAlias({"linkedInUrl"})
    private String linkedInURL;

    @JsonAlias({"githubUrl"})
    private String gitHubURL;

    @JsonIgnore
    private boolean nameProvided;
    @JsonIgnore
    private boolean emailProvided;
    @JsonIgnore
    private boolean phoneNumberProvided;
    @JsonIgnore
    private boolean bioProvided;
    @JsonIgnore
    private boolean skillsProvided;
    @JsonIgnore
    private boolean linkedInURLProvided;
    @JsonIgnore
    private boolean gitHubURLProvided;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
        this.linkedInURLProvided = true;
    }

    public String getGitHubURL() {
        return gitHubURL;
    }

    public void setGitHubURL(String gitHubURL) {
        this.gitHubURL = gitHubURL;
        this.gitHubURLProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public boolean isSkillsProvided() {
        return skillsProvided;
    }

    public boolean isLinkedInURLProvided() {
        return linkedInURLProvided;
    }

    public boolean isGitHubURLProvided() {
        return gitHubURLProvided;
    }
}
