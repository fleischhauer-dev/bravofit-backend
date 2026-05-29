package de.fherfurt.bravofit.storage.repositories;

import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.WorkoutTracker;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * The WorkoutTrackerRepository interface provides methods to interact with the persistence
 * layer for managing WorkoutTracker entities
 *
 * @author @ja6235fl
 */
public interface WorkoutTrackerRepository extends JpaRepository<WorkoutTracker, Long> {
    /**
     * Find a WorkoutTracker entity created by a specific user.
     *
     * @param user The user who created the WorkoutTracker entity.
     * @return The found WorkoutTracker entity, or null if not found.
     */
    WorkoutTracker findByCreatedBy(User user);

    /**
     * Delete a WorkoutTracker entity created by a specific user.
     *
     * @param user The user whose WorkoutTracker entity will be deleted.
     */
    void deleteByCreatedBy(User user);
}

