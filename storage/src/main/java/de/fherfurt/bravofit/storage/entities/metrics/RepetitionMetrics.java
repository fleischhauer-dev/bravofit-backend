package de.fherfurt.bravofit.storage.entities.metrics;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.OrderColumn;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class to track metrics related to repetition exercises, also extends the Metrics class
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@DiscriminatorValue("REPETITION")
public class RepetitionMetrics extends Metrics {
    private Integer sets;
    @ElementCollection
    @OrderColumn
    private List<Integer> reps;
    @ElementCollection
    @OrderColumn
    private List<Float> weightsInKg;

    public RepetitionMetrics(Exercise exercise, MetricsType type, TrackedWorkout trackedWorkout, Workout workout, User createdBy) {
        super(exercise, type, trackedWorkout, workout, createdBy);
        this.sets = null;
        this.reps = new ArrayList<>();
        this.weightsInKg = new ArrayList<>();
    }

    public RepetitionMetrics(Long id, long created, long updated, Exercise exercise, Integer breakTimeInSeconds, MetricsType type, TrackedWorkout trackedWorkout, Workout workout, User createdBy, Integer sets, List<Integer> reps, List<Float> weightsInKg) {
        super(id, created, updated, exercise, breakTimeInSeconds, type, trackedWorkout, workout, createdBy);
        this.sets = sets;
        this.reps = reps != null ? new ArrayList<>(reps) : new ArrayList<>();
        this.weightsInKg = weightsInKg != null ? new ArrayList<>(weightsInKg) : new ArrayList<>();
    }
}
