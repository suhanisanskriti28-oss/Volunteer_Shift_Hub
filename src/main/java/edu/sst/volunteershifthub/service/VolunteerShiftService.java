package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPageResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.exception.VolunteerShiftNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VolunteerShiftService {

    private final VolunteerShiftRepository volunteerShiftRepository;
    private final OrganizerProfileRepository organizerProfileRepository;

    public VolunteerShiftService(
        VolunteerShiftRepository volunteerShiftRepository,
        OrganizerProfileRepository organizerProfileRepository
    ) {
        this.volunteerShiftRepository = volunteerShiftRepository;
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        VolunteerShift shift = new VolunteerShift();
        shift.setTitle(request.getTitle().trim());
        shift.setDescription(request.getDescription().trim());
        shift.setCauseTags(normalizeTags(request.getCauseTags()));
        shift.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<VolunteerShift> resultPage = volunteerShiftRepository.findAll(pageable);
        return toPageResponse(resultPage);
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        VolunteerShift shift = getShiftOrThrow(id);
        return toResponse(shift);
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift existing = getShiftOrThrow(id);
        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        existing.setTitle(request.getTitle().trim());
        existing.setDescription(request.getDescription().trim());
        existing.setCauseTags(normalizeTags(request.getCauseTags()));
        existing.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift existing = getShiftOrThrow(id);

        if (request.isTitleSpecified()) {
            if (request.getTitle() == null || request.getTitle().isBlank()) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("title", "Title must not be null or blank")
                );
            }
            existing.setTitle(request.getTitle().trim());
        }

        if (request.isDescriptionSpecified()) {
            if (request.getDescription() == null || request.getDescription().isBlank()) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("description", "Description must not be null or blank")
                );
            }
            existing.setDescription(request.getDescription().trim());
        }

        if (request.isCauseTagsSpecified()) {
            if (request.getCauseTags() == null) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("causeTags", "Cause tags must not be null")
                );
            }
            existing.setCauseTags(normalizeTags(request.getCauseTags()));
        }

        if (request.isOwnerIdSpecified()) {
            if (request.getOwnerId() == null) {
                throw new InvalidRequestException(
                    "Validation failed",
                    Map.of("ownerId", "Owner ID must not be null")
                );
            }
            OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());
            existing.setOwner(owner);
        }

        VolunteerShift saved = volunteerShiftRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse searchByTag(String tag, int page, int size) {
        String trimmedTag = validateAndTrimTag(tag);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<VolunteerShift> resultPage = volunteerShiftRepository.findDistinctByTag(
            trimmedTag,
            pageable
        );
        return toPageResponse(resultPage);
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (!organizerProfileRepository.existsById(ownerId)) {
            throw new OrganizerProfileNotFoundException(
                "Organizer profile not found with id: " + ownerId
            );
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<VolunteerShift> resultPage = volunteerShiftRepository.findByOwner_Id(ownerId, pageable);
        return toPageResponse(resultPage);
    }

    private VolunteerShift getShiftOrThrow(Long id) {
        return volunteerShiftRepository.findById(id)
            .orElseThrow(() -> new VolunteerShiftNotFoundException(
                "Volunteer shift not found with id: " + id
            ));
    }

    private OrganizerProfile getOwnerOrThrow(Long ownerId) {
        return organizerProfileRepository.findById(ownerId)
            .orElseThrow(() -> new OrganizerProfileNotFoundException(
                "Organizer profile not found with id: " + ownerId
            ));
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

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
            shift.getId(),
            shift.getTitle(),
            shift.getDescription(),
            new HashSet<>(shift.getCauseTags()),
            shift.getOwner().getId()
        );
    }

    private VolunteerShiftPageResponse toPageResponse(Page<VolunteerShift> resultPage) {
        List<VolunteerShiftResponse> content = resultPage.getContent()
            .stream()
            .map(this::toResponse)
            .toList();
        boolean noMatches = resultPage.getTotalElements() == 0;
        return new VolunteerShiftPageResponse(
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
