package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Partial update (PATCH) DTO for Project.
 * Omitted fields remain unchanged.
 * Explicit null on optional githubUrl clears it to null;
 * explicit null on techStack or members clears the collection;
 * explicit null on required non-null fields (projectTitle, description, ownerId) is ignored.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private String description;
    private List<String> techStack;
    private Long ownerId;
    private String githubUrl;
    private List<ProjectMemberRequestDTO> members;

    @JsonIgnore
    private boolean projectTitleProvided;
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean techStackProvided;
    @JsonIgnore
    private boolean ownerIdProvided;
    @JsonIgnore
    private boolean githubUrlProvided;
    @JsonIgnore
    private boolean membersProvided;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackProvided = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersProvided = true;
    }

    public boolean isProjectTitleProvided() {
        return projectTitleProvided;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public boolean isTechStackProvided() {
        return techStackProvided;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }

    public boolean isMembersProvided() {
        return membersProvided;
    }
}
