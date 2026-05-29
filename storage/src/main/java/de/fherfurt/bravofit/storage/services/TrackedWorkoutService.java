package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutModel;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutPageModel;
import de.fherfurt.bravofit.storage.repositories.MetricsRepository;
import de.fherfurt.bravofit.storage.repositories.TrackedWorkoutRepository;
import de.fherfurt.bravofit.storage.repositories.UserRepository;
import de.fherfurt.bravofit.storage.services.helper.PaginationHelper;
import de.fherfurt.bravofit.storage.services.helper.TrackedWorkoutServiceHelper;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.specifications.DefaultSpecifications;
import de.fherfurt.bravofit.storage.services.helper.specifications.TrackedWorkoutSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing and interacting with tracked workout data.
 *
 * @author @ja6235fl
 */
@Service
public class TrackedWorkoutService {
    private final TrackedWorkoutServiceHelper trackedWorkoutServiceHelper;
    private final TrackedWorkoutRepository trackedWorkoutRepository;
    private final MetricsRepository metricsRepository;
    private final UserRepository userRepository;

    public TrackedWorkoutService(TrackedWorkoutServiceHelper trackedWorkoutServiceHelper, TrackedWorkoutRepository trackedWorkoutRepository, MetricsRepository metricsRepository, UserRepository userRepository) {
        this.trackedWorkoutServiceHelper = trackedWorkoutServiceHelper;
        this.trackedWorkoutRepository = trackedWorkoutRepository;
        this.metricsRepository = metricsRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves a list of tracked workouts based on workout ID and filter parameters.
     *
     * @param workoutId           The ID of the workout associated with the tracked workouts.
     * @param defaultFilterParams The default filter parameters for pagination and sorting.
     * @return A ResponseEntity containing a list of TrackedWorkoutModels with status code ok.
     */
    public ResponseEntity<List<TrackedWorkoutModel>> getAllTrackedWorkouts(Long workoutId, DefaultFilterParams defaultFilterParams) {
        Pageable pageable = PaginationHelper.createPageable(
                defaultFilterParams.getPageNumber(),
                defaultFilterParams.getPageSize(),
                defaultFilterParams.getSortBy(),
                defaultFilterParams.getSortOder());
        Specification<TrackedWorkout> filter = Specification
                .where(TrackedWorkoutSpecifications.withWorkout(workoutId))
                .and(DefaultSpecifications.withDateFilter(defaultFilterParams.getDateFilter(), defaultFilterParams.getDate()))
                .and(DefaultSpecifications.withCreatedByEmail(defaultFilterParams.getEmail()));
        Page<TrackedWorkout> trackedWorkouts = trackedWorkoutRepository.findAll(filter, pageable);
        List<TrackedWorkoutModel> trackedWorkoutModels = new ArrayList<>();
        for (TrackedWorkout trackedWorkout : trackedWorkouts) {
            trackedWorkoutModels.add(new TrackedWorkoutModel(trackedWorkout));
        }
        return ResponseEntity
                .ok()
                .body(trackedWorkoutModels);
    }

    /**
     * Retrieves a single tracked workout by its ID and the associated user's email.
     *
     * @param id    The ID of the tracked workout to retrieve.
     * @param email The email of the user associated with the tracked workout.
     * @return A ResponseEntity containing the requested TrackedWorkoutPageModel with status code ok if the exercise exists, otherwise status code bad request.
     */
    public ResponseEntity<TrackedWorkoutPageModel> getTrackedWorkout(Long id, String email) {
        User user = userRepository.findByEmail(email);
        TrackedWorkout trackedWorkout = trackedWorkoutRepository.findByIdAndCreatedBy(id, user);
        if (trackedWorkout == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        return ResponseEntity
                .ok()
                .body(new TrackedWorkoutPageModel(trackedWorkout));
    }

    /**
     * Updates an existing tracked workout for the specified user.
     *
     * @param id                              The ID of the tracked workout to update.
     * @param email                           The email of the user associated with the tracked workout.
     * @param trackedWorkoutPageModelToUpdate The tracked workout data to update.
     * @return A ResponseEntity containing the updated TrackedWorkoutPageModel with status code ok if the exercise exists, otherwise status code bad request.
     */
    public ResponseEntity<TrackedWorkoutPageModel> updateTrackedWorkout(Long id, String email, TrackedWorkoutPageModel trackedWorkoutPageModelToUpdate) {
        User userFromDb = userRepository.findByEmail(email);
        TrackedWorkout trackedWorkoutResult = trackedWorkoutServiceHelper.updateTrackedWorkout(id, userFromDb, trackedWorkoutPageModelToUpdate, false);
        if (trackedWorkoutResult == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        return ResponseEntity
                .ok()
                .body(new TrackedWorkoutPageModel(trackedWorkoutResult));
    }

    /**
     * Deletes a tracked workout owned by the specified user.
     *
     * @param id    The ID of the tracked workout to delete.
     * @param email The email of the user deleting the tracked workout.
     * @return A ResponseEntity with status code ok if the tracked workout exists, otherwise status code bad request.
     */
    public ResponseEntity deleteTrackedWorkout(Long id, String email) {
        User user = userRepository.findByEmail(email);
        TrackedWorkout trackedWorkoutFromDb = trackedWorkoutRepository.findByIdAndCreatedBy(id, user);
        if (trackedWorkoutFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        List<Metrics> exerciseMetrics = trackedWorkoutFromDb.getExerciseMetrics();
        for (Metrics exerciseMetric : exerciseMetrics) {
            if (exerciseMetric != null) {
                metricsRepository.delete(exerciseMetric);
            }
        }
        trackedWorkoutRepository.delete(trackedWorkoutFromDb);
        return ResponseEntity
                .ok()
                .build();
    }
}
