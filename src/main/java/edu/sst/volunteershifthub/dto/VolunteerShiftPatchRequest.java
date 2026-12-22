package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * Partial update DTO for VolunteerShift.
 * Tracks whether each field was present in the JSON payload so omitted fields
 * can be distinguished from explicitly supplied null values.
 */
public class VolunteerShiftPatchRequest {

    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    private boolean titleSpecified;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    private boolean descriptionSpecified;

    private Set<@NotBlank(message = "Cause tag must not be blank") String> causeTags;
    private boolean causeTagsSpecified;

    private Long ownerId;
    private boolean ownerIdSpecified;

    public VolunteerShiftPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleSpecified = true;
    }

    public boolean isTitleSpecified() {
        return titleSpecified;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionSpecified = true;
    }

    public boolean isDescriptionSpecified() {
        return descriptionSpecified;
    }

    public Set<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(Set<String> causeTags) {
        this.causeTags = causeTags;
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
