package edu.sst.volunteershifthub.dto;

import java.util.Set;

public class OrganizerProfileResponse {

    private Long id;
    private String organizationName;
    private String email;
    private String mission;
    private Set<String> causes;

    public OrganizerProfileResponse() {
    }

    public OrganizerProfileResponse(
        Long id,
        String organizationName,
        String email,
        String mission,
        Set<String> causes
    ) {
        this.id = id;
        this.organizationName = organizationName;
        this.email = email;
        this.mission = mission;
        this.causes = causes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public Set<String> getCauses() {
        return causes;
    }

    public void setCauses(Set<String> causes) {
        this.causes = causes;
    }
}
