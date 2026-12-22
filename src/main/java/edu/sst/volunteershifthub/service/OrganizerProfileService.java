package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateEmailException;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.ResourceNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository organizerProfileRepository;

    public OrganizerProfileService(OrganizerProfileRepository organizerProfileRepository) {
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        String normalizedEmail = request.getEmail().trim();
        ensureEmailAvailable(normalizedEmail, null);

        OrganizerProfile profile = new OrganizerProfile();
        profile.setOrganizationName(request.getOrganizationName().trim());
        profile.setEmail(normalizedEmail);
        profile.setMission(normalizeOptionalText(request.getMission()));
        profile.setCauses(normalizeTags(request.getCauses()));

        OrganizerProfile saved = organizerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return organizerProfileRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        OrganizerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile existing = getProfileOrThrow(id);
        String normalizedEmail = request.getEmail().trim();
        ensureEmailAvailable(normalizedEmail, id);

        existing.setOrganizationName(request.getOrganizationName().trim());
        existing.setEmail(normalizedEmail);
        existing.setMission(normalizeOptionalText(request.getMission()));
        existing.setCauses(normalizeTags(request.getCauses()));

        OrganizerProfile saved = organizerProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile existing = getProfileOrThrow(id);

        if (request.isOrganizationNameSpecified()) {
            if (request.getOrganizationName() == null || request.getOrganizationName().isBlank()) {
                throw new InvalidRequestException("Organization name must not be null or blank");
            }
            existing.setOrganizationName(request.getOrganizationName().trim());
        }

        if (request.isEmailSpecified()) {
            if (request.getEmail() == null || request.getEmail().isBlank()) {
                throw new InvalidRequestException("Email must not be null or blank");
            }
            String normalizedEmail = request.getEmail().trim();
            ensureEmailAvailable(normalizedEmail, id);
            existing.setEmail(normalizedEmail);
        }

        if (request.isMissionSpecified()) {
            // Explicit null clears optional mission; non-null updates it.
            existing.setMission(normalizeOptionalText(request.getMission()));
        }

        if (request.isCausesSpecified()) {
            // Explicit null clears the cause tags set; non-null replaces it.
            existing.setCauses(normalizeTags(request.getCauses()));
        }

        OrganizerProfile saved = organizerProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return organizerProfileRepository.findDistinctByTag(tag.trim())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private OrganizerProfile getProfileOrThrow(Long id) {
        return organizerProfileRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Organizer profile not found with id: " + id
            ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        Optional<OrganizerProfile> existing = organizerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentProfileId)) {
            throw new DuplicateEmailException(
                "An organizer profile with email '" + email + "' already exists"
            );
        }
    }

    private String normalizeOptionalText(String value) {
        return value != null ? value.trim() : null;
    }

    private Set<String> normalizeTags(Set<String> tags) {
        Set<String> normalized = new HashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && !tag.isBlank()) {
                    normalized.add(tag.trim());
                }
            }
        }
        return normalized;
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
            profile.getId(),
            profile.getOrganizationName(),
            profile.getEmail(),
            profile.getMission(),
            new HashSet<>(profile.getCauses())
        );
    }
}
