
package edu.sst.volunteershifthub.entity;

import jakarta.persistence.*;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "organizer_profile")
public class OrganizerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String organizationName;

    @Column(nullable = false, unique = true)
    private String email;

    private String mission;

    @ElementCollection
    @CollectionTable(
        name = "organizer_causes",
        joinColumns = @JoinColumn(name = "organizer_id")
    )
    @Column(name = "cause")
    private Set<String> causes = new HashSet<>();

    @OneToMany(mappedBy = "owner")
    private List<VolunteerShift> shifts = new ArrayList<>();

    public OrganizerProfile() {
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
        this.causes = causes != null ? new HashSet<>(causes) : new HashSet<>();
    }

    public List<VolunteerShift> getShifts() {
        return shifts;
    }

    public void setShifts(List<VolunteerShift> shifts) {
        this.shifts = shifts != null ? shifts : new ArrayList<>();
    }
}
