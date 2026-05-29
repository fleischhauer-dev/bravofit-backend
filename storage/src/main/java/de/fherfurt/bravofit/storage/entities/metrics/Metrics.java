package de.fherfurt.bravofit.storage.entities.metrics;

import de.fherfurt.bravofit.storage.entities.*;
import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Abstract entity class to provide common Exercise metrics fields
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "EXERCISE_TYPE")
public abstract class Metrics extends AbstractDatabaseEntity {
    @JoinColumn(nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    protected Exercise exercise;
    protected Integer breakTimeInSeconds;
    @Column(nullable = false)
    protected MetricsType type;
    @ManyToOne(fetch = FetchType.LAZY)
    protected TrackedWorkout trackedWorkout;
    @ManyToOne(fetch = FetchType.LAZY)
    protected Workout workout;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    protected User createdBy;

    public Metrics(Exercise exercise, MetricsType type, TrackedWorkout trackedWorkout, Workout workout, User createdBy) {
        super();
        this.exercise = exercise;
        this.breakTimeInSeconds = null;
        this.type = type;
        this.trackedWorkout = trackedWorkout;
        this.workout = workout;
        this.createdBy = createdBy;
    }

    public Metrics(Long id, long created, long updated, Exercise exercise, Integer breakTimeInSeconds, MetricsType type, TrackedWorkout trackedWorkout, Workout workout, User createdBy) {
        super(id, created, updated);
        this.exercise = exercise;
        this.breakTimeInSeconds = breakTimeInSeconds;
        this.type = type;
        this.trackedWorkout = trackedWorkout;
        this.workout = workout;
        this.createdBy = createdBy;
    }
}
