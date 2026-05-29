package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.Tag;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * The `ExerciseModel` class represents a model that encapsulates information from a `ExerciseModel`
 * entity for presentation purposes
 *
 * @author @ni8624sc
 */
@Getter
@Setter
@NoArgsConstructor
public class ExerciseModel {
    @NotNull
    @Positive
    private Long id;
    @PositiveOrZero
    @NotNull
    private Long createdAt;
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

    public ExerciseModel(Exercise exercise) {
        this.id = exercise.getId();
        this.createdAt = exercise.getCreated();
        this.name = exercise.getName();
        this.description = exercise.getDescription();
        this.steps = exercise.getSteps();
        this.difficulty = exercise.getDifficulty();
        this.exerciseExecution = exercise.getExerciseExecution();
        this.type = exercise.getType();
        this.muscles = exercise.getMuscles();
        this.tags = createTagModelList(exercise.getTags());
    }

    /**
     * Creates a list of TagModel instances from a list of Tag entities
     *
     * @param tags list of Tag entities to create TagModel instances from
     * @return list of TagModel instances
     */
    private List<TagModel> createTagModelList(List<Tag> tags) {
        List<TagModel> tagModels = new ArrayList<>();
        for (Tag newTag : tags) {
            tagModels.add(new TagModel(newTag));
        }
        return tagModels;
    }
}
