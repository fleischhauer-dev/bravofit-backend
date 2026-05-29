package de.fherfurt.bravofit.storage.services.helper.specifications;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

/**
 * A utility class that provides Specifications for querying workouts based on various criteria
 *
 * @author @ni8624sc
 */
public class WorkoutSpecifications {
    /**
     * Creates a Specification for filtering workouts based on the provided goal.
     *
     * @param goal The workout goal to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided goal is WorkoutGoal.ALL, returns null (no filtering by goal).
     * Otherwise, returns a Specification that filters by matching the "goal" attribute of the Workout entity with the provided goal.
     */
    public static Specification<Workout> withGoal(WorkoutGoal goal) {
        if (goal == WorkoutGoal.ALL) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("goal"), goal);
    }

    /**
     * Creates a Specification for filtering workouts based on the provided exercise name.
     *
     * @param exerciseName The exercise name to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise name is empty, returns null (no filtering by exercise).
     * Otherwise, returns a Specification that filters by matching the "name" attribute of the Exercise entity associated with the Workout entity.
     */
    public static Specification<Workout> withExercise(String exerciseName) {
        if (exerciseName.equals("")) {
            return null;
        }
        return (root, query, criteriaBuilder) -> {
            Join<Workout, Exercise> exerciseJoin = root.join("exerciseInOrder");

            return criteriaBuilder.equal(exerciseJoin.get("name"), exerciseName);
        };
    }
}
