package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The `TrackedWorkoutModel` class represents a model that encapsulates information from a `TrackedWorkout`
 * entity for presentation purposes
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
public class TrackedWorkoutModel {
    @NotNull
    @Positive
    private Long id;
    @NotNull
    @Positive
    private Long workoutId;
    @PositiveOrZero
    private long startTime;
    @PositiveOrZero
    private Long endTime;

    public TrackedWorkoutModel(TrackedWorkout trackedWorkout) {
        this.id = trackedWorkout.getId();
        this.workoutId = trackedWorkout.getWorkout().getId();
        this.startTime = trackedWorkout.getStartTime();
        this.endTime = trackedWorkout.getEndTime();
    }
}
