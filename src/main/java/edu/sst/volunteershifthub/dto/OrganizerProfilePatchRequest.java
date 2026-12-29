package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Partial update DTO for OrganizerProfile.
 * Tracks whether each field was present in the JSON payload so omitted fields
 * can be distinguished from explicitly supplied null values.
 */
public class OrganizerProfilePatchRequest {

    @Size(min = 2, max = 100, message = "Organization name must be between 2 and 100 characters")
    private String organizationName;
    private boolean organizationNameSpecified;

    @Email(message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;
    private boolean emailSpecified;

    @Size(min = 5, max = 1000, message = "Mission must be between 5 and 1000 characters")
    private String mission;
    private boolean missionSpecified;

    @Size(max = 10, message = "Causes must not exceed 10 items")
    private Set<
        @NotBlank(message = "Cause tag must not be blank")
        @Size(min = 1, max = 40, message = "Cause tag must be between 1 and 40 characters")
        String
    > causes;
    private boolean causesSpecified;

    public OrganizerProfilePatchRequest() {
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName != null ? organizationName.trim() : null;
        this.organizationNameSpecified = true;
    }

    public boolean isOrganizationNameSpecified() {
        return organizationNameSpecified;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
        this.emailSpecified = true;
    }

    public boolean isEmailSpecified() {
        return emailSpecified;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission != null ? mission.trim() : null;
        this.missionSpecified = true;
    }

    public boolean isMissionSpecified() {
        return missionSpecified;
    }

    public Set<String> getCauses() {
        return causes;
    }

    public void setCauses(Set<String> causes) {
        if (causes == null) {
            this.causes = null;
        } else {
            Set<String> trimmed = new LinkedHashSet<>();
            for (String tag : causes) {
                trimmed.add(tag != null ? tag.trim() : null);
            }
            this.causes = trimmed;
        }
        this.causesSpecified = true;
    }

    public boolean isCausesSpecified() {
        return causesSpecified;
    }
}
