package de.fherfurt.bravofit.storage.services.helper.specifications;

import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import org.springframework.data.jpa.domain.Specification;

/**
 * A utility class that provides Specifications for querying trackedWorkouts based on various criteria
 *
 * @author @ja6235fl
 */
public class TrackedWorkoutSpecifications {
    /**
     * Creates a Specification for filtering tracked workouts by workout ID.
     *
     * @param workoutId The workout ID to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided workout ID is 0, returns null (no filtering by workout ID).
     * Otherwise, returns a Specification that filters by matching the "workout" attribute's ID with the provided workout ID.
     */
    public static Specification<TrackedWorkout> withWorkout(Long workoutId) {
        if (workoutId == 0) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("workout").get("id"), workoutId);
    }
}

