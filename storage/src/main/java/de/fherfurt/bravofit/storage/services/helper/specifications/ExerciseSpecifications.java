package de.fherfurt.bravofit.storage.services.helper.specifications;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import org.springframework.data.jpa.domain.Specification;

/**
 * A utility class that provides Specifications for querying exercises based on various criteria
 *
 * @author @ni8624sc
 */
public class ExerciseSpecifications {
    /**
     * Creates a Specification for filtering exercises based on the provided difficulty level.
     *
     * @param exerciseDifficulty The exercise difficulty to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided difficulty is ExerciseDifficulty.ALL, returns null (no filtering by difficulty).
     * Otherwise, returns a Specification that filters by matching the "difficulty" attribute of the Exercise entity with the provided difficulty.
     */
    public static Specification<Exercise> withDifficulty(ExerciseDifficulty exerciseDifficulty) {
        if (exerciseDifficulty == ExerciseDifficulty.ALL) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("difficulty"), exerciseDifficulty);
    }

    /**
     * Creates a Specification for filtering exercises based on the provided exercise execution type.
     *
     * @param exerciseExecution The exercise execution type to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise execution type is ExerciseExecution.ALL, returns null (no filtering by execution type).
     * Otherwise, returns a Specification that filters by matching the "exerciseExecution" attribute of the Exercise entity with the provided execution type.
     */
    public static Specification<Exercise> withExerciseExecution(ExerciseExecution exerciseExecution) {
        if (exerciseExecution == ExerciseExecution.ALL) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("exerciseExecution"), exerciseExecution);
    }

    /**
     * Creates a Specification for filtering exercises based on the provided exercise type.
     *
     * @param exerciseType The exercise type to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise type is ExerciseType.NO_FILTER, returns null (no filtering by exercise type).
     * Otherwise, returns a Specification that filters by matching the "type" attribute of the Exercise entity with the provided exercise type.
     */
    public static Specification<Exercise> withType(ExerciseType exerciseType) {
        if (exerciseType == ExerciseType.NO_FILTER) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("type"), exerciseType);
    }

    /**
     * Creates a Specification for filtering exercises based on the provided muscle.
     *
     * @param muscle The muscle to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided muscle is Muscle.ALL, returns null (no filtering by muscle).
     * Otherwise, returns a Specification that filters by checking if the provided muscle is a member of the "muscles" collection attribute of the Exercise entity.
     */
    public static Specification<Exercise> withMuscle(Muscle muscle) {
        if (muscle == Muscle.ALL) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isMember(muscle, root.get("muscles"));
    }
}
