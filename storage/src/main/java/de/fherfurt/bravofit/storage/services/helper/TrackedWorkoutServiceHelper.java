package de.fherfurt.bravofit.storage.services.helper;

import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutModel;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutPageModel;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.repositories.TrackedWorkoutRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Helper class with TrackedWorkout related methods for multiple services
 *
 * @author @ja6235fl
 */
@Component
public class TrackedWorkoutServiceHelper {
    private final TrackedWorkoutRepository trackedWorkoutRepository;
    private final MetricsServiceHelper metricsServiceHelper;

    public TrackedWorkoutServiceHelper(TrackedWorkoutRepository trackedWorkoutRepository, MetricsServiceHelper metricsServiceHelper) {
        this.trackedWorkoutRepository = trackedWorkoutRepository;
        this.metricsServiceHelper = metricsServiceHelper;
    }

    /**
     * Updates a tracked workout based on the provided data.
     *
     * @param id                      The ID of the tracked workout.
     * @param userFromDb              The user associated with the tracked workout.
     * @param trackedWorkoutPageModel The tracked workout data to update.
     * @param isEndSession            Indicates whether the session is ending.
     * @return The updated tracked workout, or null in case of not found, invalid or duplicate metrics included
     */
    public TrackedWorkout updateTrackedWorkout(Long id, User userFromDb, TrackedWorkoutPageModel trackedWorkoutPageModel, boolean isEndSession) {
        TrackedWorkout trackedWorkoutFromDb = trackedWorkoutRepository.findByIdAndCreatedBy(trackedWorkoutPageModel.getId(), userFromDb);
        if (trackedWorkoutFromDb == null || (!Objects.equals(id, trackedWorkoutPageModel.getId()))) {
            return null;
        }

        List<Long> metricsFromDbIds = trackedWorkoutFromDb.getExerciseMetrics()
                .stream()
                .map(Metrics::getId)
                .collect(Collectors.toList());

        for (MetricsModel metricsModel : trackedWorkoutPageModel.getExerciseMetrics()) {
            if (!metricsFromDbIds.contains(metricsModel.getId())) {
                return null;
            }
        }

        List<Metrics> metricsToUpdate = metricsServiceHelper.updateMetricsList(trackedWorkoutPageModel.getExerciseMetrics());
        if (metricsToUpdate == null) {
            return null;
        }
        Long endTime = getEndTime(isEndSession, trackedWorkoutPageModel);

        TrackedWorkout trackedWorkout = new TrackedWorkout(
                trackedWorkoutFromDb.getWorkout(),
                metricsToUpdate,
                trackedWorkoutPageModel.getStartTime(),
                endTime,
                userFromDb,
                trackedWorkoutPageModel.getId(),
                trackedWorkoutFromDb.getCreated(),
                trackedWorkoutFromDb.getUpdated()
        );

        metricsServiceHelper.deleteRemovedMetrics(trackedWorkoutFromDb.getExerciseMetrics(), trackedWorkoutPageModel.getExerciseMetrics());
        return trackedWorkoutRepository.saveAndFlush(trackedWorkout);
    }

    /**
     * Calculates the end time for a tracked workout session based on the session state and provided data.
     *
     * @param isEndSession                Indicates whether the session is ending.
     * @param trackedWorkoutModelToUpdate The tracked workout data to update.
     * @return The calculated end time in milliseconds or endTime from updateModel.
     */
    private Long getEndTime(boolean isEndSession, TrackedWorkoutModel trackedWorkoutModelToUpdate) {
        Long result;
        if (isEndSession) {
            result = System.currentTimeMillis();
        } else {
            result = trackedWorkoutModelToUpdate.getEndTime();
        }
        return result;
    }
}
