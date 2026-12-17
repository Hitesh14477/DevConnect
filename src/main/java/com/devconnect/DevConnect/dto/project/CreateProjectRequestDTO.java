package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public class CreateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    private String description;

    private List<String> techStack;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<ProjectMemberRequestDTO> members;

    public CreateProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
    }
}
