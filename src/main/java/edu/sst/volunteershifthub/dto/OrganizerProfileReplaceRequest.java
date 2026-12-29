package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

public class OrganizerProfileReplaceRequest {

    @NotBlank(message = "Organization name is required")
    @Size(min = 2, max = 100, message = "Organization name must be between 2 and 100 characters")
    private String organizationName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;

    @NotBlank(message = "Mission is required")
    @Size(min = 5, max = 1000, message = "Mission must be between 5 and 1000 characters")
    private String mission;

    @NotNull(message = "Causes are required")
    @Size(max = 10, message = "Causes must not exceed 10 items")
    private Set<
        @NotBlank(message = "Cause tag must not be blank")
        @Size(min = 1, max = 40, message = "Cause tag must be between 1 and 40 characters")
        String
    > causes;

    public OrganizerProfileReplaceRequest() {
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName != null ? organizationName.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission != null ? mission.trim() : null;
    }

    public Set<String> getCauses() {
        return causes;
    }

    public void setCauses(Set<String> causes) {
        if (causes == null) {
            this.causes = null;
            return;
        }
        Set<String> trimmed = new LinkedHashSet<>();
        for (String tag : causes) {
            trimmed.add(tag != null ? tag.trim() : null);
        }
        this.causes = trimmed;
    }
}
