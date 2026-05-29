package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.WorkoutTracker;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Range;

import java.time.DayOfWeek;
import java.util.List;

/**
 * The `WorkoutTrackerModel` class represents a model that encapsulates information from a `WorkoutTracker`
 * entity for presentation purposes
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutTrackerModel {
    @Positive
    private Long workoutId;
    @Positive
    private Long trackedWorkoutId;
    private boolean isWorkoutDue;
    private boolean workoutIsOnce;
    private boolean workoutIsRecurring;
    @Range(min = 1, max = 30, message = "Must be between 1-30")
    private Integer recurringIntervalInDays;
    private long nextIntervalDay;
    private List<DayOfWeek> recurringDaysOfWeek;

    public WorkoutTrackerModel(WorkoutTracker workoutTracker) {
        this.workoutId = workoutTracker.getCurrentWorkoutId();
        this.trackedWorkoutId = workoutTracker.getCurrentTrackedWorkoutId();
        this.isWorkoutDue = workoutTracker.isWorkoutDue();
        this.workoutIsOnce = workoutTracker.isWorkoutIsOnce();
        this.workoutIsRecurring = workoutTracker.isWorkoutIsRecurring();
        this.recurringIntervalInDays = workoutTracker.getRecurringIntervalInDays();
        this.nextIntervalDay = workoutTracker.getNextIntervalDay();
        this.recurringDaysOfWeek = workoutTracker.getRecurringDaysOfWeek();
    }
}
