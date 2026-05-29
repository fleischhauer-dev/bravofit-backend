package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * The `WorkoutModel` class represents a model that encapsulates information from a `Workout`
 * entity for presentation purposes
 *
 * @author @ni8624sc
 */
@Getter
@Setter
@NoArgsConstructor
public class WorkoutModel {
    @NotNull
    @Positive
    private Long id;
    @PositiveOrZero
    private long createdAt;
    @NotBlank
    @Size(max = 30, message = "Invalid name, maximum size is 30")
    private String name;
    private WorkoutGoal goal;
    @Valid
    private List<TagModel> tags;

    public WorkoutModel(Workout workout) {
        this.id = workout.getId();
        this.createdAt = workout.getCreated();
        this.name = workout.getName();
        this.goal = workout.getGoal();
        this.tags = createModelList(workout.getTags(), TagModel::new);
    }

    /**
     * Creates a list of model instances using the provided mapping function
     *
     * @param items           list of source items to create model instances from
     * @param mappingFunction mapping function to convert each source item to a model instance
     * @param <T>             type of source items
     * @param <M>             type of model instances
     * @return list of model instances
     */
    protected <T, M> List<M> createModelList(List<T> items, Function<T, M> mappingFunction) {
        List<M> models = new ArrayList<>();
        for (T item : items) {
            models.add(mappingFunction.apply(item));
        }
        return models;
    }
}

