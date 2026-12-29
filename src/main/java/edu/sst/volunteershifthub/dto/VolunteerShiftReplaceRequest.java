package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

public class VolunteerShiftReplaceRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @NotNull(message = "Cause tags are required")
    @Size(max = 10, message = "Cause tags must not exceed 10 items")
    private Set<
        @NotBlank(message = "Cause tag must not be blank")
        @Size(min = 1, max = 40, message = "Cause tag must be between 1 and 40 characters")
        String
    > causeTags;

    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be a positive integer")
    private Long ownerId;

    public VolunteerShiftReplaceRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title.trim() : null;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
    }

    public Set<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(Set<String> causeTags) {
        if (causeTags == null) {
            this.causeTags = null;
            return;
        }
        Set<String> trimmed = new LinkedHashSet<>();
        for (String tag : causeTags) {
            trimmed.add(tag != null ? tag.trim() : null);
        }
        this.causeTags = trimmed;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
