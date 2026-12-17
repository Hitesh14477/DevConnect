package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private List<String> techStack;
    private Long ownerId;
    private String ownerName;
    private String githubUrl;
    private List<ProjectMemberSummaryDTO> members;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.projectId = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.description = project.getDescription();
        dto.techStack = project.getTechStack() == null
                ? Collections.emptyList()
                : project.getTechStack().stream().map(Skill::getName).toList();
        dto.ownerId = project.getOwner() != null ? project.getOwner().getDeveloperId() : null;
        dto.ownerName = project.getOwner() != null ? project.getOwner().getName() : null;
        dto.githubUrl = project.getGithubUrl();
        dto.members = project.getMembers() == null
                ? Collections.emptyList()
                : project.getMembers().stream().map(ProjectMemberSummaryDTO::from).toList();
        dto.createdAt = project.getCreatedAt();
        return dto;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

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

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDTO> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
