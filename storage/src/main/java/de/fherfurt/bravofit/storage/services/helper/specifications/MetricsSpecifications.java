package de.fherfurt.bravofit.storage.services.helper.specifications;

import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import org.springframework.data.jpa.domain.Specification;

/**
 * A utility class that provides Specifications for querying metrics based on various criteria
 *
 * @author @ja6235fl
 */
public class MetricsSpecifications {
    /**
     * Creates a Specification for filtering metrics by exercise ID.
     *
     * @param exerciseId The exercise ID to filter metrics by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise ID is 0, returns null (no filtering by exercise ID).
     * Otherwise, returns a Specification that filters by matching the "exercise" attribute's "id" with the provided exercise ID.
     */
    public static Specification<Metrics> withExerciseId(Long exerciseId) {
        if (exerciseId == 0) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("exercise").get("id"), exerciseId);
    }

    /**
     * Creates a Specification for filtering metrics by break time in seconds.
     *
     * @param breakTimeInSeconds The break time in seconds to filter metrics by.
     * @return A Specification object representing the filtering condition.
     * If the provided break time is less than 0, returns null (no filtering by break time).
     * Otherwise, returns a Specification that filters by matching the "breakTimeInSeconds" attribute with the provided break time.
     */
    public static Specification<Metrics> withBreakTimeInSeconds(Integer breakTimeInSeconds) {
        if (breakTimeInSeconds < 0) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("breakTimeInSeconds"), breakTimeInSeconds);
    }

    /**
     * Creates a Specification for filtering metrics by exercise type.
     *
     * @param exerciseType The exercise type to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise type indicates no filtering, returns null (no filtering by exercise type).
     * Otherwise, returns a Specification that filters by matching the "exercise" attribute's "type" with the provided exercise type.
     */
    public static Specification<Metrics> withExerciseType(ExerciseType exerciseType) {
        if (isExerciseTypeNoFilter(exerciseType)) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("exercise").get("type"), exerciseType);
    }

    /**
     * Checks value of exerciseType
     *
     * @param exerciseType The ExerciseType to check
     * @return A boolean true when ExerciseType.NO_FILTER, else false
     */
    private static boolean isExerciseTypeNoFilter(ExerciseType exerciseType) {
        return exerciseType == ExerciseType.NO_FILTER;
    }

    /**
     * Creates a Specification for filtering metrics by metrics type.
     *
     * @param metricsType The metrics type to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided metrics type is MetricsType.ALL, returns null (no filtering by metrics type).
     * Otherwise, returns a Specification that filters by matching the "type" attribute with the provided metrics type.
     */
    public static Specification<Metrics> withMetricsType(MetricsType metricsType) {
        if (metricsType == MetricsType.ALL) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("type"), metricsType);
    }

    /**
     * Creates a Specification for filtering metrics by duration in minutes.
     *
     * @param exerciseType      The exercise type to consider while filtering.
     * @param durationInMinutes The duration in minutes to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise type indicates no filtering or duration is less than 0, returns null (no filtering by duration).
     * Otherwise, returns a Specification that filters by matching the "durationInMinutes" attribute with the provided duration in minutes.
     */
    public static Specification<Metrics> withDurationInMinutes(ExerciseType exerciseType, Integer durationInMinutes) {
        if (isExerciseTypeNoFilter(exerciseType) || (durationInMinutes < 0)) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("durationInMinutes"), durationInMinutes);
    }

    /**
     * Creates a Specification for filtering metrics by intervals.
     *
     * @param exerciseType The exercise type to consider while filtering.
     * @param intervals    The intervals to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise type indicates no filtering or intervals are less than 1, returns null (no filtering by intervals).
     * Otherwise, returns a Specification that filters by matching the "intervals" attribute with the provided intervals.
     */
    public static Specification<Metrics> withIntervals(ExerciseType exerciseType, Integer intervals) {
        if (isExerciseTypeNoFilter(exerciseType) || (intervals < 1)) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("intervals"), intervals);
    }

    /**
     * Creates a Specification for filtering metrics by sets.
     *
     * @param exerciseType The exercise type to consider while filtering.
     * @param sets         The number of sets to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise type indicates no filtering or the number of sets is less than 1, returns null (no filtering by sets).
     * Otherwise, returns a Specification that filters by matching the "sets" attribute with the provided number of sets.
     */
    public static Specification<Metrics> withSets(ExerciseType exerciseType, Integer sets) {
        if (isExerciseTypeNoFilter(exerciseType) || (sets < 1)) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("sets"), sets);
    }

    /**
     * Creates a Specification for filtering metrics by including repetitions.
     *
     * @param exerciseType The exercise type to consider while filtering.
     * @param rep          The number of repetitions to include.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise type indicates no filtering or the number of repetitions is less than 1, returns null (no filtering by repetitions).
     * Otherwise, returns a Specification that filters by checking if the provided number of repetitions is included in the "reps" attribute.
     */
    public static Specification<Metrics> withRepsIncludes(ExerciseType exerciseType, Integer rep) {
        if (isExerciseTypeNoFilter(exerciseType) || (rep < 1)) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isMember(rep, root.get("reps"));
    }

    /**
     * Creates a Specification for filtering metrics by including weights.
     *
     * @param exerciseType The exercise type to consider while filtering.
     * @param weight       The weight value to include.
     * @return A Specification object representing the filtering condition.
     * If the provided exercise type indicates no filtering or the weight value is less than 0, returns null (no filtering by weights).
     * Otherwise, returns a Specification that filters by checking if the provided weight value is included in the "weightsInKg" attribute.
     */
    public static Specification<Metrics> withWeightsIncludes(ExerciseType exerciseType, Float weight) {
        if (isExerciseTypeNoFilter(exerciseType) || (weight < 0)) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isMember(weight, root.get("weightsInKg"));
    }

}

