package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * The `ExerciseCreateModel` class represents a model that encapsulates information for the creation of a new `Exercise`
 * entity
 *
 * @author @ni8624sc
 */
@Getter
@Setter
@NoArgsConstructor
public class ExerciseCreateModel {
    @NotBlank
    @Size(max = 30, message = "Invalid name, maximum size is 30")
    private String name;
    @Size(max = 200, message = "Invalid description, maximum size is 200")
    private String description;
    private List<String> steps;
    private ExerciseDifficulty difficulty;
    private ExerciseExecution exerciseExecution;
    @NotNull
    private ExerciseType type;
    private List<Muscle> muscles;
    @Valid
    private List<TagModel> tags;
}
