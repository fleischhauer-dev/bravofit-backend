package de.fherfurt.bravofit.storage.entities;

import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.metrics.EnduranceMetrics;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.entities.metrics.RepetitionMetrics;
import de.fherfurt.bravofit.storage.models.metrics.EnduranceMetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.RepetitionMetricsModel;

/**
 * Factory Method class with static methods to turn MetricsModel into Metrics entities
 *
 * @author @ja6235fl
 */
public class MetricsFactory {
    /**
     * Creates Metrics instance from a MetricsModel and an existing Metrics entity
     *
     * @param metricsModel  MetricsModel with updated data
     * @param metricsFromDb old Metrics from database
     * @return updated Metrics instance
     */
    public static Metrics createMetricsFromModel(MetricsModel metricsModel, Metrics metricsFromDb) {
        if (metricsModel instanceof EnduranceMetricsModel) {
            EnduranceMetricsModel enduranceMetricsModel = (EnduranceMetricsModel) metricsModel;
            return new EnduranceMetrics(
                    metricsFromDb.getId(),
                    metricsFromDb.getCreated(),
                    metricsFromDb.getUpdated(),
                    metricsFromDb.getExercise(),
                    metricsModel.getBreakTimeInSeconds(),
                    metricsFromDb.getType(),
                    metricsFromDb.getTrackedWorkout(),
                    metricsFromDb.getWorkout(),
                    metricsFromDb.getCreatedBy(),
                    enduranceMetricsModel.getDurationInMinutes(),
                    enduranceMetricsModel.getIntervals()
            );
        } else {
            RepetitionMetricsModel repetitionMetricsModel = (RepetitionMetricsModel) metricsModel;
            return new RepetitionMetrics(
                    metricsFromDb.getId(),
                    metricsFromDb.getCreated(),
                    metricsFromDb.getUpdated(),
                    metricsFromDb.getExercise(),
                    metricsModel.getBreakTimeInSeconds(),
                    metricsFromDb.getType(),
                    metricsFromDb.getTrackedWorkout(),
                    metricsFromDb.getWorkout(),
                    metricsFromDb.getCreatedBy(),
                    repetitionMetricsModel.getSets(),
                    repetitionMetricsModel.getReps(),
                    repetitionMetricsModel.getWeightsInKg()
            );
        }
    }

    /**
     * Creates new Metrics for TrackedWorkout
     *
     * @param exercise       Exercise for metrics and its type
     * @param trackedWorkout TrackedWorkout to be part of
     * @param user           Creator
     * @return new Metrics Instance
     */
    public static Metrics createNewMetricsForTracked(Exercise exercise, TrackedWorkout trackedWorkout, User user) {
        if (exercise.getType() == ExerciseType.ENDURANCE) {
            return new EnduranceMetrics(
                    exercise,
                    MetricsType.TRACKED,
                    trackedWorkout,
                    null,
                    user
            );
        } else {
            return new RepetitionMetrics(
                    exercise,
                    MetricsType.TRACKED,
                    trackedWorkout,
                    null,
                    user
            );
        }
    }

    /**
     * Creates new Metrics for Workout
     *
     * @param exercise Exercise for metrics and its type
     * @param workout  Workout to be part of
     * @param user     Creator
     * @return new Metrics Instance
     */
    public static Metrics createNewMetricsForWorkout(Exercise exercise, Workout workout, User user) {
        if (exercise.getType() == ExerciseType.ENDURANCE) {
            return new EnduranceMetrics(
                    exercise,
                    MetricsType.GOAL,
                    null,
                    workout,
                    user
            );
        } else {
            return new RepetitionMetrics(
                    exercise,
                    MetricsType.GOAL,
                    null,
                    workout,
                    user
            );
        }
    }
}

