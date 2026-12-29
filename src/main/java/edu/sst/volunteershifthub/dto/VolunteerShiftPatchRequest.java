package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Partial update DTO for VolunteerShift.
 * Tracks whether each field was present in the JSON payload so omitted fields
 * can be distinguished from explicitly supplied null values.
 */
public class VolunteerShiftPatchRequest {

    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
    private String title;
    private boolean titleSpecified;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;
    private boolean descriptionSpecified;

    @Size(max = 10, message = "Cause tags must not exceed 10 items")
    private Set<
        @NotBlank(message = "Cause tag must not be blank")
        @Size(min = 1, max = 40, message = "Cause tag must be between 1 and 40 characters")
        String
    > causeTags;
    private boolean causeTagsSpecified;

    @Positive(message = "Owner ID must be a positive integer")
    private Long ownerId;
    private boolean ownerIdSpecified;

    public VolunteerShiftPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title.trim() : null;
        this.titleSpecified = true;
    }

    public boolean isTitleSpecified() {
        return titleSpecified;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
        this.descriptionSpecified = true;
    }

    public boolean isDescriptionSpecified() {
        return descriptionSpecified;
    }

    public Set<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(Set<String> causeTags) {
        if (causeTags == null) {
            this.causeTags = null;
        } else {
            Set<String> trimmed = new LinkedHashSet<>();
            for (String tag : causeTags) {
                trimmed.add(tag != null ? tag.trim() : null);
            }
            this.causeTags = trimmed;
        }
        this.causeTagsSpecified = true;
    }

    public boolean isCauseTagsSpecified() {
        return causeTagsSpecified;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdSpecified = true;
    }

    public boolean isOwnerIdSpecified() {
        return ownerIdSpecified;
    }
}
