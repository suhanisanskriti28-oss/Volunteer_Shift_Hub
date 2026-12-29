package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePageResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateOrganizerProfileEmailException;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
        profile.setMission(request.getMission().trim());
        profile.setCauses(normalizeTags(request.getCauses()));

        OrganizerProfile saved = saveWithEmailConflictTranslation(profile, normalizedEmail);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<OrganizerProfile> resultPage = organizerProfileRepository.findAll(pageable);
        return toPageResponse(resultPage);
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
        existing.setMission(request.getMission().trim());
        existing.setCauses(normalizeTags(request.getCauses()));

        OrganizerProfile saved = saveWithEmailConflictTranslation(existing, normalizedEmail);
        return toResponse(saved);
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile existing = getProfileOrThrow(id);

        if (request.isOrganizationNameSpecified()) {
            if (request.getOrganizationName() == null || request.getOrganizationName().isBlank()) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("organizationName", "Organization name must not be null or blank")
                );
            }
            existing.setOrganizationName(request.getOrganizationName().trim());
        }

        if (request.isEmailSpecified()) {
            if (request.getEmail() == null || request.getEmail().isBlank()) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("email", "Email must not be null or blank")
                );
            }
            String normalizedEmail = request.getEmail().trim();
            ensureEmailAvailable(normalizedEmail, id);
            existing.setEmail(normalizedEmail);
        }

        if (request.isMissionSpecified()) {
            if (request.getMission() == null || request.getMission().isBlank()) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("mission", "Mission must not be null or blank")
                );
            }
            existing.setMission(request.getMission().trim());
        }

        if (request.isCausesSpecified()) {
            if (request.getCauses() == null) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("causes", "Causes must not be null")
                );
            }
            existing.setCauses(normalizeTags(request.getCauses()));
        }

        OrganizerProfile saved = saveWithEmailConflictTranslation(existing, existing.getEmail());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse searchByTag(String tag, int page, int size) {
        String trimmedTag = validateAndTrimTag(tag);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<OrganizerProfile> resultPage = organizerProfileRepository.findDistinctByTag(
            trimmedTag,
            pageable
        );
        return toPageResponse(resultPage);
    }

    private OrganizerProfile getProfileOrThrow(Long id) {
        return organizerProfileRepository.findById(id)
            .orElseThrow(() -> new OrganizerProfileNotFoundException(
                "Organizer profile not found with id: " + id
            ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        Optional<OrganizerProfile> existing = organizerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentProfileId)) {
            throw new DuplicateOrganizerProfileEmailException(
                "An organizer profile with email '" + email + "' already exists"
            );
        }
    }

    private OrganizerProfile saveWithEmailConflictTranslation(OrganizerProfile profile, String email) {
        try {
            // Flush immediately inside the transaction so unique constraint violations are caught here.
            return organizerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateOrganizerProfileEmailException(
                "An organizer profile with email '" + email + "' already exists"
            );
        }
    }

    private String validateAndTrimTag(String tag) {
        String trimmed = tag != null ? tag.trim() : "";
        if (trimmed.isEmpty() || trimmed.length() > 40) {
            throw new InvalidRequestException(
                "Validation failed",
                Map.of("tag", "Tag must be between 1 and 40 nonblank characters")
            );
        }
        return trimmed;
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

    private OrganizerProfilePageResponse toPageResponse(Page<OrganizerProfile> resultPage) {
        List<OrganizerProfileResponse> content = resultPage.getContent()
            .stream()
            .map(this::toResponse)
            .toList();
        boolean noMatches = resultPage.getTotalElements() == 0;
        return new OrganizerProfilePageResponse(
            content,
            resultPage.getNumber(),
            resultPage.getSize(),
            resultPage.getTotalElements(),
            resultPage.getTotalPages(),
            noMatches ? true : resultPage.isFirst(),
            noMatches ? true : resultPage.isLast()
        );
    }
}
