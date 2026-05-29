package de.fherfurt.bravofit.storage.repositories;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * The ExerciseRepository interface provides methods to interact with the persistence
 * layer for managing Exercise entities.
 *
 * @author @ni8624sc
 */
public interface ExerciseRepository extends JpaRepository<Exercise, Long>, JpaSpecificationExecutor<Exercise> {
    /**
     * Find an Exercise entity by its ID and the user who created it.
     *
     * @param id   The ID of the Exercise entity to find.
     * @param user The user who created the Exercise entity.
     * @return The found Exercise entity, or null if not found.
     */
    Exercise findByIdAndCreatedBy(Long id, User user);

    /**
     * Delete all Exercise entities that were created by a specific user.
     *
     * @param user The user whose Exercise entities should be deleted.
     */
    void deleteAllByCreatedBy(User user);
}