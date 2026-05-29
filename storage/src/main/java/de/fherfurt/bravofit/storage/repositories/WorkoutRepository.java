package de.fherfurt.bravofit.storage.repositories;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * The WorkoutRepository interface provides methods to interact with the persistence
 * layer for managing Workout entities
 *
 * @author @ni8624sc
 */
public interface WorkoutRepository extends JpaRepository<Workout, Long>, JpaSpecificationExecutor<Workout> {
    /**
     * Find a Workout entity by its ID and the user who created it.
     *
     * @param id   The ID of the Workout entity to find.
     * @param user The user who created the Workout entity.
     * @return The found Workout entity, or null if not found.
     */
    Workout findByIdAndCreatedBy(Long id, User user);

    /**
     * Find all Workout entities created by a specific user and containing a specific exercise.
     *
     * @param user     The user who created the Workout entities.
     * @param exercise The exercise to search for within the Workouts.
     * @return A list of Workout entities containing the specified exercise.
     */
    List<Workout> findAllByCreatedByAndExerciseInOrderContaining(User user, Exercise exercise);

    /**
     * Delete all Workout entities created by a specific user.
     *
     * @param user The user whose Workout entities will be deleted.
     */
    void deleteAllByCreatedBy(User user);
}