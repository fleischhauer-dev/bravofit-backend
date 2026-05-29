package de.fherfurt.bravofit.storage.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class representing WorkoutTracker for scheduling workouts of User
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class WorkoutTracker extends AbstractDatabaseEntity {
    private Long currentWorkoutId;
    private Long currentTrackedWorkoutId;
    private boolean workoutIsOnce;
    private boolean workoutIsRecurring;
    private Integer recurringIntervalInDays;
    @Temporal(TemporalType.TIMESTAMP)
    private long nextIntervalDay;
    @ElementCollection(fetch = FetchType.EAGER)
    private List<DayOfWeek> recurringDaysOfWeek;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private User createdBy;

    public WorkoutTracker(Long id, long created, long updated, Long currentWorkoutId, Long currentTrackedWorkoutId, boolean workoutIsOnce, boolean workoutIsRecurring, Integer recurringIntervalInDays, long nextIntervalDay, List<DayOfWeek> recurringDaysOfWeek, User createdBy) {
        super(id, created, updated);
        this.currentWorkoutId = currentWorkoutId;
        this.currentTrackedWorkoutId = currentTrackedWorkoutId;
        this.workoutIsOnce = workoutIsOnce;
        this.workoutIsRecurring = workoutIsRecurring;
        this.recurringIntervalInDays = recurringIntervalInDays;
        this.nextIntervalDay = nextIntervalDay;
        this.recurringDaysOfWeek = recurringDaysOfWeek != null ? new ArrayList<>(recurringDaysOfWeek) : new ArrayList<>();
        this.createdBy = createdBy;
    }

    public WorkoutTracker(User createdBy) {
        super();
        this.currentWorkoutId = null;
        this.currentTrackedWorkoutId = null;
        this.workoutIsOnce = false;
        this.workoutIsRecurring = false;
        this.recurringIntervalInDays = null;
        this.nextIntervalDay = -1;
        this.recurringDaysOfWeek = new ArrayList<>();
        this.createdBy = createdBy;
    }

    /**
     * Check if workout is due based on its settings
     *
     * @return true if the workout is due, otherwise false
     */
    public boolean isWorkoutDue() {
        if (!workoutIsRecurring || (currentWorkoutId == null)) {
            return false;
        } else {
            LocalDate today = LocalDate.now();
            if (isRecurringDayOfWeek(today.getDayOfWeek())) {
                return true;
            } else {
                LocalDate nextIntervalDate = getNextIntervalDate();
                return today.isEqual(nextIntervalDate) || today.isAfter(nextIntervalDate);
            }
        }
    }

    /**
     * Check for recurring days containing today
     *
     * @param dayOfWeek current day
     * @return true if recurring days and is today, else false
     */
    private boolean isRecurringDayOfWeek(DayOfWeek dayOfWeek) {
        return recurringDaysOfWeek != null && recurringDaysOfWeek.contains(dayOfWeek);
    }

    /**
     * Get next interval date
     *
     * @return LocalDate of next interval day
     */
    private LocalDate getNextIntervalDate() {
        long daysSinceEpoch = nextIntervalDay / (24 * 60 * 60 * 1000);
        return LocalDate.ofEpochDay(daysSinceEpoch);
    }
}
