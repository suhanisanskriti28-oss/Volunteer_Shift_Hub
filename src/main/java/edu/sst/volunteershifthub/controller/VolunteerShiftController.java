package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPageResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/listings")
public class VolunteerShiftController {

    private final VolunteerShiftService volunteerShiftService;

    public VolunteerShiftController(VolunteerShiftService volunteerShiftService) {
        this.volunteerShiftService = volunteerShiftService;
    }

    @PostMapping
    public ResponseEntity<VolunteerShiftResponse> create(
        @Valid @RequestBody VolunteerShiftCreateRequest request
    ) {
        VolunteerShiftResponse created = volunteerShiftService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<VolunteerShiftPageResponse> findAll(
        @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
        @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size must not exceed 100") int size
    ) {
        return ResponseEntity.ok(volunteerShiftService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> findById(
        @PathVariable @Positive(message = "ID must be a positive integer") Long id
    ) {
        return ResponseEntity.ok(volunteerShiftService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> replace(
        @PathVariable @Positive(message = "ID must be a positive integer") Long id,
        @Valid @RequestBody VolunteerShiftReplaceRequest request
    ) {
        return ResponseEntity.ok(volunteerShiftService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> patch(
        @PathVariable @Positive(message = "ID must be a positive integer") Long id,
        @Valid @RequestBody VolunteerShiftPatchRequest request
    ) {
        return ResponseEntity.ok(volunteerShiftService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<VolunteerShiftPageResponse> searchByTag(
        @RequestParam @NotBlank(message = "Tag is required") String tag,
        @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
        @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size must not exceed 100") int size
    ) {
        return ResponseEntity.ok(volunteerShiftService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<VolunteerShiftPageResponse> findByOwnerId(
        @PathVariable @Positive(message = "Owner ID must be a positive integer") Long ownerId,
        @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
        @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size must not exceed 100") int size
    ) {
        return ResponseEntity.ok(volunteerShiftService.findByOwnerId(ownerId, page, size));
    }
}
