package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.ResourceNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
        shift.setDescription(normalizeOptionalText(request.getDescription()));
        shift.setCauseTags(normalizeTags(request.getCauseTags()));
        shift.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return volunteerShiftRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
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
        existing.setDescription(normalizeOptionalText(request.getDescription()));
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
                throw new InvalidRequestException("Title must not be null or blank");
            }
            existing.setTitle(request.getTitle().trim());
        }

        if (request.isDescriptionSpecified()) {
            // Explicit null clears optional description; non-null updates it.
            existing.setDescription(normalizeOptionalText(request.getDescription()));
        }

        if (request.isCauseTagsSpecified()) {
            // Explicit null clears the cause tags set; non-null replaces it.
            existing.setCauseTags(normalizeTags(request.getCauseTags()));
        }

        if (request.isOwnerIdSpecified()) {
            if (request.getOwnerId() == null) {
                throw new InvalidRequestException("Owner ID must not be null");
            }
            OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());
            existing.setOwner(owner);
        }

        VolunteerShift saved = volunteerShiftRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return volunteerShiftRepository.findDistinctByTag(tag.trim())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        if (!organizerProfileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException(
                "Organizer profile not found with id: " + ownerId
            );
        }
        return volunteerShiftRepository.findByOwner_Id(ownerId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private VolunteerShift getShiftOrThrow(Long id) {
        return volunteerShiftRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Volunteer shift not found with id: " + id
            ));
    }

    private OrganizerProfile getOwnerOrThrow(Long ownerId) {
        return organizerProfileRepository.findById(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Organizer profile not found with id: " + ownerId
            ));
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

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
            shift.getId(),
            shift.getTitle(),
            shift.getDescription(),
            new HashSet<>(shift.getCauseTags()),
            shift.getOwner().getId()
        );
    }
}
