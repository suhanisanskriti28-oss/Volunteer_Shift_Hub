package edu.sst.volunteershifthub.dto;

import java.util.Set;

public class VolunteerShiftResponse {

    private Long id;
    private String title;
    private String description;
    private Set<String> causeTags;
    private Long ownerId;

    public VolunteerShiftResponse() {
    }

    public VolunteerShiftResponse(
        Long id,
        String title,
        String description,
        Set<String> causeTags,
        Long ownerId
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.causeTags = causeTags;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(Set<String> causeTags) {
        this.causeTags = causeTags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
