package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {

    Optional<OrganizerProfile> findByEmailIgnoreCase(String email);

    // Match a complete cause tag case-insensitively and return each organizer at most once.
    @Query("SELECT DISTINCT o FROM OrganizerProfile o JOIN o.causes c WHERE LOWER(c) = LOWER(:tag)")
    List<OrganizerProfile> findDistinctByTag(@Param("tag") String tag);
}
