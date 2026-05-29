package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.entities.*;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutPageModel;
import de.fherfurt.bravofit.storage.models.WorkoutTrackerModel;
import de.fherfurt.bravofit.storage.repositories.*;
import de.fherfurt.bravofit.storage.services.helper.TrackedWorkoutServiceHelper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

/**
 * Service class for managing and interacting with workout tracking data.
 *
 * @author @ja6235fl
 */
@Service
public class WorkoutTrackerService {
    private final TrackedWorkoutServiceHelper trackedWorkoutServiceHelper;
    private final WorkoutTrackerRepository workoutTrackerRepository;
    private final TrackedWorkoutRepository trackedWorkoutRepository;
    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final MetricsRepository metricsRepository;

    public WorkoutTrackerService(TrackedWorkoutServiceHelper trackedWorkoutServiceHelper, WorkoutTrackerRepository workoutTrackerRepository, TrackedWorkoutRepository trackedWorkoutRepository, UserRepository userRepository, WorkoutRepository workoutRepository, MetricsRepository metricsRepository) {
        this.trackedWorkoutServiceHelper = trackedWorkoutServiceHelper;
        this.workoutTrackerRepository = workoutTrackerRepository;
        this.trackedWorkoutRepository = trackedWorkoutRepository;
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.metricsRepository = metricsRepository;
    }

    /**
     * Retrieves a workout tracker based on user email.
     *
     * @param email The email of the user.
     * @return A ResponseEntity containing the requested WorkoutTrackerModel with status code ok.
     */
    public ResponseEntity<WorkoutTrackerModel> getWorkoutTracker(String email) {
        User userFromDb = userRepository.findByEmail(email);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findByCreatedBy(userFromDb);
        return ResponseEntity
                .ok()
                .body(new WorkoutTrackerModel(workoutTrackerFromDb));
    }

    /**
     * Updates the schedule of the workout tracker based on the provided data.
     * If the provided data is valid and the existing workout tracker is found, the workout tracker's schedule is updated
     * with the new data. Otherwise, a bad request response is returned.
     *
     * @param email                  The email of the user whose workout tracker schedule needs to be updated.
     * @param workoutTrackerToUpdate The WorkoutTrackerModel object containing the new schedule data.
     * @return A ResponseEntity instance with the updated WorkoutTrackerModel object and status code OK
     * if the update is successful and the data is valid.
     * If the data is invalid or the existing workout tracker is not found, a bad request response is returned.
     */
    public ResponseEntity<WorkoutTrackerModel> setWorkoutTrackerSchedule(String email, WorkoutTrackerModel workoutTrackerToUpdate) {
        User userFromDb = userRepository.findByEmail(email);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findByCreatedBy(userFromDb);
        if (isWorkoutNotValid(workoutTrackerToUpdate)) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        if (isCurrPlanValid(workoutTrackerToUpdate)) {
            WorkoutTracker workoutTracker = new WorkoutTracker(
                    workoutTrackerFromDb.getId(),
                    workoutTrackerFromDb.getCreated(),
                    workoutTrackerFromDb.getUpdated(),
                    workoutTrackerToUpdate.getWorkoutId(),
                    workoutTrackerToUpdate.getTrackedWorkoutId(),
                    workoutTrackerToUpdate.isWorkoutIsOnce(),
                    workoutTrackerToUpdate.isWorkoutIsRecurring(),
                    workoutTrackerToUpdate.getRecurringIntervalInDays(),
                    workoutTrackerToUpdate.getNextIntervalDay(),
                    workoutTrackerToUpdate.getRecurringDaysOfWeek(),
                    workoutTrackerFromDb.getCreatedBy()
            );

            WorkoutTracker updatedWorkoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);

            return ResponseEntity
                    .ok()
                    .body(new WorkoutTrackerModel(updatedWorkoutTracker));
        }
        return ResponseEntity
                .badRequest()
                .build();
    }

    /**
     * Validates if the associated workout exists based on the provided WorkoutTrackerModel.
     *
     * @param workoutTrackerModel The WorkoutTrackerModel to validate.
     * @return true if the associated workout does not exist, otherwise false.
     */
    private boolean isWorkoutNotValid(WorkoutTrackerModel workoutTrackerModel) {
        if (workoutTrackerModel.getWorkoutId() != null) {
            return workoutRepository.findById(workoutTrackerModel.getWorkoutId()).isEmpty();
        }
        return true;
    }

    /**
     * Creates a new workout session for the user based on the provided workout ID.
     * If the provided workout ID is valid and corresponds to an existing workout,
     * a new tracked workout session is created for the user.
     *
     * @param email     The email of the user for whom to create the workout session.
     * @param workoutId The ID of the workout for which to create the session.
     * @return A ResponseEntity instance with the newly created TrackedWorkoutPageModel object and status code accepted
     * if the workout ID is valid and a session is successfully created.
     * If the workout ID is invalid or the creation fails, a bad request response is returned.
     */
    public ResponseEntity<TrackedWorkoutPageModel> createTrackedWorkout(String email, Long workoutId) {
        User userFromDb = userRepository.findByEmail(email);
        Optional<Workout> workoutFromDb = workoutRepository.findById(workoutId);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findByCreatedBy(userFromDb);

        if (!Objects.equals(workoutTrackerFromDb.getCurrentWorkoutId(), workoutId)) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        TrackedWorkout trackedWorkout = new TrackedWorkout(
                workoutFromDb.get(),
                userFromDb
        );
        TrackedWorkout createdTrackedWorkout = trackedWorkoutRepository.saveAndFlush(trackedWorkout);

        ArrayList<Metrics> trackedMetrics = new ArrayList<>();
        for (Exercise exercise : workoutFromDb.get().getExerciseInOrder()) {
            Metrics metrics = MetricsFactory.createNewMetricsForTracked(exercise, createdTrackedWorkout, userFromDb);
            trackedMetrics.add(metrics);
        }
        metricsRepository.saveAllAndFlush(trackedMetrics);

        createdTrackedWorkout.setExerciseMetrics(trackedMetrics);
        trackedWorkoutRepository.saveAndFlush(createdTrackedWorkout);

        workoutTrackerFromDb.setCurrentTrackedWorkoutId(createdTrackedWorkout.getId());
        workoutTrackerRepository.saveAndFlush(workoutTrackerFromDb);
        return ResponseEntity
                .accepted()
                .body(new TrackedWorkoutPageModel(createdTrackedWorkout));
    }

    /**
     * Ends the current workout session for the user and updates the workout tracker accordingly.
     * If the provided TrackedWorkoutPageModel corresponds to the user's current tracked workout session,
     * the session is updated with end time and metrics, and the workout tracker is updated based on the session type.
     *
     * @param email                           The email of the user who owns the current session.
     * @param trackedWorkoutPageModelToUpdate The TrackedWorkoutPageModel containing updated session data.
     * @return A ResponseEntity containing an updated WorkoutTrackerModel object with status code OK
     * if the session update is successful and the session matches the current tracked session.
     * If the session does not match or the update fails, a bad request response is returned.
     */
    public ResponseEntity<WorkoutTrackerModel> endTrackedWorkout(String email, TrackedWorkoutPageModel trackedWorkoutPageModelToUpdate) {
        User userFromDb = userRepository.findByEmail(email);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findByCreatedBy(userFromDb);
        if (!Objects.equals(workoutTrackerFromDb.getCurrentTrackedWorkoutId(), trackedWorkoutPageModelToUpdate.getId())) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        TrackedWorkout result = trackedWorkoutServiceHelper.updateTrackedWorkout(trackedWorkoutPageModelToUpdate.getId(), userFromDb, trackedWorkoutPageModelToUpdate, true);
        if (result == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        if (workoutTrackerFromDb.isWorkoutIsOnce()) {
            workoutTrackerFromDb.setCurrentWorkoutId(null);
            workoutTrackerFromDb.setWorkoutIsOnce(false);
        } else if (workoutTrackerFromDb.getRecurringIntervalInDays() != null) {
            Integer recurringIntervalInDays = workoutTrackerFromDb.getRecurringIntervalInDays();
            LocalDate currentDate = LocalDate.now();
            LocalDate nextIntervalDate = currentDate.plusDays(recurringIntervalInDays);
            long nextIntervalDay = nextIntervalDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
            workoutTrackerFromDb.setNextIntervalDay(nextIntervalDay);
        }
        workoutTrackerFromDb.setCurrentTrackedWorkoutId(null);
        WorkoutTracker updatedWorkoutTracker = workoutTrackerRepository.saveAndFlush(workoutTrackerFromDb);

        return ResponseEntity
                .ok()
                .body(new WorkoutTrackerModel(updatedWorkoutTracker));
    }

    /**
     * Validates whether the current workout tracking plan is valid.
     *
     * @param workoutTrackerModel The WorkoutTrackerModel containing plan details.
     * @return True if the plan is valid, otherwise false.
     */
    private boolean isCurrPlanValid(WorkoutTrackerModel workoutTrackerModel) {
        boolean workoutIsOnce = workoutTrackerModel.isWorkoutIsOnce();
        boolean workoutIsRecurring = workoutTrackerModel.isWorkoutIsRecurring();
        Integer recurringIntervalInDays = workoutTrackerModel.getRecurringIntervalInDays();
        List<DayOfWeek> recurringDays = workoutTrackerModel.getRecurringDaysOfWeek();

        if (workoutIsOnce == workoutIsRecurring) {
            return false;
        } else if (workoutIsOnce) {
            return isWorkoutOnceValid(recurringIntervalInDays, recurringDays);
        } else {
            return isRecurringConfigValid(recurringIntervalInDays, recurringDays);
        }
    }

    /**
     * Checks if the recurring configuration is valid
     *
     * @param recurringIntervalInDays Entered recurring Interval in Days
     * @param recurringDays           List of entered Days of the Week
     * @return Boolen true if valid config, else false
     */
    private boolean isRecurringConfigValid(Integer recurringIntervalInDays, List<DayOfWeek> recurringDays) {
        boolean hasRecurringDays = !recurringDays.isEmpty();
        boolean hasRecurringInterval = recurringIntervalInDays != null;

        if (hasRecurringDays == hasRecurringInterval) {
            return false;
        } else if (hasRecurringDays) {
            return areDistinctRecurringDays(recurringDays);
        } else {
            return isRecurringIntervalValid(recurringIntervalInDays);
        }
    }

    /**
     * Checks if entered recurring Days of Week are distinct
     *
     * @param recurringDays List of entered recurring Days of Week
     * @return Boolean true if distinct List, else false
     */
    private boolean areDistinctRecurringDays(List<DayOfWeek> recurringDays) {
        HashSet<DayOfWeek> uniqueDays = new HashSet<>(recurringDays);
        return uniqueDays.size() == recurringDays.size();
    }

    /**
     * Checks if entered recurring Interval in Days is between 1-30
     *
     * @param recurringIntervalInDays entered Interval number
     * @return Boolean true if in range, else false
     */
    private boolean isRecurringIntervalValid(Integer recurringIntervalInDays) {
        return recurringIntervalInDays > 0 && recurringIntervalInDays < 31;
    }

    /**
     * Checks if recurring config is default for once config to be valid
     *
     * @param recurringIntervalInDays entered recurring Interval number
     * @param recurringDays           entered List of Days of Week
     * @return Boolean true if recurring config is default, else false
     */
    private boolean isWorkoutOnceValid(Integer recurringIntervalInDays, List<DayOfWeek> recurringDays) {
        return recurringIntervalInDays == null && recurringDays.isEmpty();
    }
}

