package de.fherfurt.bravofit.storage.entities.metrics;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity class to track metrics related to endurance exercises, also extends the Metrics class
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@DiscriminatorValue("ENDURANCE")
public class EnduranceMetrics extends Metrics {
    private Integer durationInMinutes;
    private Integer intervals;

    public EnduranceMetrics(Exercise exercise, MetricsType type, TrackedWorkout trackedWorkout, Workout workout, User createdBy) {
        super(exercise, type, trackedWorkout, workout, createdBy);
        this.durationInMinutes = null;
        this.intervals = null;
    }

    public EnduranceMetrics(Long id, long created, long updated, Exercise exercise, Integer breakTimeInSeconds, MetricsType type, TrackedWorkout trackedWorkout, Workout workout, User createdBy, Integer durationInMinutes, Integer intervals) {
        super(id, created, updated, exercise, breakTimeInSeconds, type, trackedWorkout, workout, createdBy);
        this.durationInMinutes = durationInMinutes;
        this.intervals = intervals;
    }
}
