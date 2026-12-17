package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId)
                .map(DeveloperResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        if (developerRepository.existsByEmailOrPhoneNumber(dto.getEmail(), dto.getPhoneNumber())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(dto.getName());
        newDeveloper.setEmail(dto.getEmail());
        newDeveloper.setPhoneNumber(dto.getPhoneNumber());
        newDeveloper.setBio(dto.getBio());
        newDeveloper.setLinkedInURL(dto.getLinkedInURL());
        newDeveloper.setGitHubURL(dto.getGitHubURL());
        newDeveloper.setSkills(skillResolver.resolveByNames(dto.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    public Optional<DeveloperResponseDTO> replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Optional<Developer> existingOpt = developerRepository.findById(developerId);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        checkUniqueConflicts(developerId, dto.getEmail(), dto.getPhoneNumber());

        Developer existing = existingOpt.get();
        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setBio(dto.getBio());
        existing.setLinkedInURL(dto.getLinkedInURL());
        existing.setGitHubURL(dto.getGitHubURL());
        existing.setSkills(skillResolver.resolveByNames(dto.getSkills()));

        Developer saved = developerRepository.save(existing);
        return Optional.of(DeveloperResponseDTO.from(saved));
    }

    @Override
    public Optional<DeveloperResponseDTO> updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Optional<Developer> existingOpt = developerRepository.findById(developerId);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Developer existing = existingOpt.get();

        String nextEmail = dto.isEmailProvided() && dto.getEmail() != null ? dto.getEmail() : existing.getEmail();
        String nextPhone = dto.isPhoneNumberProvided() && dto.getPhoneNumber() != null ? dto.getPhoneNumber() : existing.getPhoneNumber();
        checkUniqueConflicts(developerId, nextEmail, nextPhone);

        if (dto.isNameProvided() && dto.getName() != null && !dto.getName().isBlank()) {
            existing.setName(dto.getName());
        }
        if (dto.isEmailProvided() && dto.getEmail() != null && !dto.getEmail().isBlank()) {
            existing.setEmail(dto.getEmail());
        }
        if (dto.isPhoneNumberProvided() && dto.getPhoneNumber() != null && !dto.getPhoneNumber().isBlank()) {
            existing.setPhoneNumber(dto.getPhoneNumber());
        }
        if (dto.isBioProvided() && dto.getBio() != null && !dto.getBio().isBlank()) {
            existing.setBio(dto.getBio());
        }
        if (dto.isLinkedInURLProvided()) {
            existing.setLinkedInURL(dto.getLinkedInURL());
        }
        if (dto.isGitHubURLProvided()) {
            existing.setGitHubURL(dto.getGitHubURL());
        }
        if (dto.isSkillsProvided()) {
            existing.setSkills(skillResolver.resolveByNames(dto.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return Optional.of(DeveloperResponseDTO.from(saved));
    }

    private void checkUniqueConflicts(Long developerId, String email, String phoneNumber) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number already in use");
        }
    }
}
