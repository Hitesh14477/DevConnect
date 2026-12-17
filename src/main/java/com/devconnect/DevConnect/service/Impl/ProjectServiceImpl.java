package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(ProjectResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillName(skill).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        if (dto.getProjectTitle() != null && projectRepository.existsByProjectTitle(dto.getProjectTitle())) {
            return null;
        }

        Developer owner = resolveDeveloper(dto.getOwnerId());

        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(dto.getGithubUrl());
        project.setTechStack(skillResolver.resolveByNames(dto.getTechStack()));
        project.setMembers(resolveMembers(project, dto.getMembers()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    public Optional<ProjectResponseDTO> replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Optional<Project> existingOpt = projectRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        if (dto.getProjectTitle() != null
                && projectRepository.existsByProjectTitleAndProjectIdNot(dto.getProjectTitle(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project title already exists");
        }

        Developer owner = resolveDeveloper(dto.getOwnerId());

        Project existing = existingOpt.get();
        existing.setProjectTitle(dto.getProjectTitle());
        existing.setDescription(dto.getDescription());
        existing.setOwner(owner);
        existing.setGithubUrl(dto.getGithubUrl());
        existing.setTechStack(skillResolver.resolveByNames(dto.getTechStack()));
        syncMembers(existing, dto.getMembers());

        Project saved = projectRepository.save(existing);
        return Optional.of(ProjectResponseDTO.from(saved));
    }

    @Override
    public Optional<ProjectResponseDTO> updateProject(Long id, PatchProjectRequestDTO dto) {
        Optional<Project> existingOpt = projectRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Project existing = existingOpt.get();

        if (dto.isProjectTitleProvided() && dto.getProjectTitle() != null && !dto.getProjectTitle().isBlank()) {
            if (projectRepository.existsByProjectTitleAndProjectIdNot(dto.getProjectTitle(), id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Project title already exists");
            }
            existing.setProjectTitle(dto.getProjectTitle());
        }
        if (dto.isDescriptionProvided() && dto.getDescription() != null && !dto.getDescription().isBlank()) {
            existing.setDescription(dto.getDescription());
        }
        if (dto.isOwnerIdProvided() && dto.getOwnerId() != null) {
            existing.setOwner(resolveDeveloper(dto.getOwnerId()));
        }
        if (dto.isGithubUrlProvided()) {
            existing.setGithubUrl(dto.getGithubUrl());
        }
        if (dto.isTechStackProvided()) {
            existing.setTechStack(skillResolver.resolveByNames(dto.getTechStack()));
        }
        if (dto.isMembersProvided()) {
            syncMembers(existing, dto.getMembers());
        }

        Project saved = projectRepository.save(existing);
        return Optional.of(ProjectResponseDTO.from(saved));
    }

    private Developer resolveDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));
    }

    private void syncMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            project.getMembers().clear();
            return;
        }
        Map<Long, ProjectMemberRequestDTO> desiredByDevId = new LinkedHashMap<>();
        for (ProjectMemberRequestDTO req : memberRequests) {
            if (req != null && req.getDeveloperId() != null) {
                desiredByDevId.put(req.getDeveloperId(), req);
            }
        }
        project.getMembers().removeIf(existing ->
                existing.getDeveloper() == null
                        || !desiredByDevId.containsKey(existing.getDeveloper().getDeveloperId()));

        Map<Long, ProjectMember> existingByDevId = new LinkedHashMap<>();
        for (ProjectMember member : project.getMembers()) {
            existingByDevId.put(member.getDeveloper().getDeveloperId(), member);
        }

        for (ProjectMemberRequestDTO req : desiredByDevId.values()) {
            ProjectMemberRole role = req.getRole() != null ? req.getRole() : ProjectMemberRole.CONTRIBUTOR;
            ProjectMember existingMember = existingByDevId.get(req.getDeveloperId());
            if (existingMember != null) {
                existingMember.setRole(role);
            } else {
                Developer dev = resolveDeveloper(req.getDeveloperId());
                project.getMembers().add(new ProjectMember(dev, project, role));
            }
        }
    }

    private List<ProjectMember> resolveMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, ProjectMemberRequestDTO> uniqueMembers = new LinkedHashMap<>();
        for (ProjectMemberRequestDTO req : memberRequests) {
            if (req != null && req.getDeveloperId() != null) {
                uniqueMembers.put(req.getDeveloperId(), req);
            }
        }
        List<ProjectMember> resolved = new ArrayList<>();
        for (ProjectMemberRequestDTO req : uniqueMembers.values()) {
            Developer dev = resolveDeveloper(req.getDeveloperId());
            ProjectMemberRole role = req.getRole() != null ? req.getRole() : ProjectMemberRole.CONTRIBUTOR;
            resolved.add(new ProjectMember(dev, project, role));
        }
        return resolved;
    }
}
