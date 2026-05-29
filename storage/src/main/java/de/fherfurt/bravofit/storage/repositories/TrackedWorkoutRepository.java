package de.fherfurt.bravofit.storage.repositories;

import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * The TrackedWorkoutRepository interface provides methods to interact with the persistence
 * layer for managing TrackedWorkout entities
 *
 * @author @ja6235fl
 */
public interface TrackedWorkoutRepository extends JpaRepository<TrackedWorkout, Long>, JpaSpecificationExecutor<TrackedWorkout> {
    /**
     * Find a TrackedWorkout entity by its ID and the user who created it.
     *
     * @param id   The ID of the TrackedWorkout entity to find.
     * @param user The user who created the TrackedWorkout entity.
     * @return The found TrackedWorkout entity, or null if not found.
     */
    TrackedWorkout findByIdAndCreatedBy(Long id, User user);

    /**
     * Find all TrackedWorkout entities created by a specific user for a given workout.
     *
     * @param user    The user who created the TrackedWorkout entities.
     * @param workout The workout associated with the TrackedWorkout entities.
     * @return A list of TrackedWorkout entities that match the criteria.
     */
    List<TrackedWorkout> findAllByCreatedByAndWorkout(User user, Workout workout);

    /**
     * Delete all TrackedWorkout entities that were created by a specific user.
     *
     * @param user The user whose TrackedWorkout entities should be deleted.
     */
    void deleteAllByCreatedBy(User user);
}
