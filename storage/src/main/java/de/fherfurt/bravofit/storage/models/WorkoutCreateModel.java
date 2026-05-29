package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * The `WorkoutCreateModel` class represents a model that encapsulates information for the creation of a new `Workout`
 * entity
 *
 * @author @ni8624sc
 */
@Getter
@Setter
@NoArgsConstructor
public class WorkoutCreateModel {
    @NotBlank
    @Size(max = 30, message = "Invalid name, maximum size is 30")
    private String name;
    private WorkoutGoal goal;
    @Valid
    private List<TagModel> tags;
    @Valid
    private List<ExerciseModel> exerciseInOrder;
    @Valid
    private List<MetricsModel> exerciseGoals;
}
