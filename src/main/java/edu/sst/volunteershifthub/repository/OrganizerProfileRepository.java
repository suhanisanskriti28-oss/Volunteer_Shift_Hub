package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {

    Optional<OrganizerProfile> findByEmailIgnoreCase(String email);

    @Override
    Page<OrganizerProfile> findAll(Pageable pageable);

    // Match a complete cause tag case-insensitively with an accurate distinct count for pagination.
    @Query(
        value = "SELECT DISTINCT o FROM OrganizerProfile o JOIN o.causes c WHERE LOWER(c) = LOWER(:tag)",
        countQuery = "SELECT COUNT(DISTINCT o) FROM OrganizerProfile o JOIN o.causes c WHERE LOWER(c) = LOWER(:tag)"
    )
    Page<OrganizerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
