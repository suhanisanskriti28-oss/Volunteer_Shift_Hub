package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * Partial update DTO for OrganizerProfile.
 * Tracks whether each field was present in the JSON payload so omitted fields
 * can be distinguished from explicitly supplied null values.
 */
public class OrganizerProfilePatchRequest {

    @Size(max = 255, message = "Organization name must not exceed 255 characters")
    private String organizationName;
    private boolean organizationNameSpecified;

    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;
    private boolean emailSpecified;

    @Size(max = 1000, message = "Mission must not exceed 1000 characters")
    private String mission;
    private boolean missionSpecified;

    private Set<@NotBlank(message = "Cause tag must not be blank") String> causes;
    private boolean causesSpecified;

    public OrganizerProfilePatchRequest() {
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
        this.organizationNameSpecified = true;
    }

    public boolean isOrganizationNameSpecified() {
        return organizationNameSpecified;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailSpecified = true;
    }

    public boolean isEmailSpecified() {
        return emailSpecified;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
        this.missionSpecified = true;
    }

    public boolean isMissionSpecified() {
        return missionSpecified;
    }

    public Set<String> getCauses() {
        return causes;
    }

    public void setCauses(Set<String> causes) {
        this.causes = causes;
        this.causesSpecified = true;
    }

    public boolean isCausesSpecified() {
        return causesSpecified;
    }
}
