package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * The `WorkoutPageModel` represents a model for a workout page.
 * It encapsulates additional information such as exercise order and exercise goals
 * And extends WorkoutModel
 *
 * @author @ni8624sc
 */
@Getter
@Setter
@NoArgsConstructor
public class WorkoutPageModel extends WorkoutModel {
    @Valid
    private List<ExerciseModel> exerciseInOrder;
    @Valid
    private List<MetricsModel> exerciseGoals;

    public WorkoutPageModel(Workout workout) {
        super(workout);
        this.exerciseInOrder = createModelList(workout.getExerciseInOrder(), ExerciseModel::new);
        this.exerciseGoals = createMetricsModelList(workout.getExerciseGoals());
    }

    /**
     * Creates list of MetricsModel instances from a list of Metrics entities
     *
     * @param metrics list of Metrics entities to create MetricsModel instances from
     * @return list of MetricsModel instances
     */
    private List<MetricsModel> createMetricsModelList(List<Metrics> metrics) {
        List<MetricsModel> metricsModels = new ArrayList<>();
        for (Metrics newMetric : metrics) {
            if (newMetric != null) {
                metricsModels.add(MetricsModelFactory.createMetricsModel(newMetric));
            }
        }
        return metricsModels;
    }
}
