package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * The `TrackedWorkoutPageModel` represents a model for a trackedWorkout page
 * It encapsulates additional information such as exercise metrics
 * And extends TrackedWorkoutModel
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
public class TrackedWorkoutPageModel extends TrackedWorkoutModel {
    @Valid
    private List<MetricsModel> exerciseMetrics;

    public TrackedWorkoutPageModel(TrackedWorkout trackedWorkout) {
        super(trackedWorkout);
        this.exerciseMetrics = new ArrayList<>();
        for (Metrics metrics : trackedWorkout.getExerciseMetrics()) {
            if (metrics != null) {
                MetricsModel metricsModel = MetricsModelFactory.createMetricsModel(metrics);
                exerciseMetrics.add(metricsModel);
            }
        }
    }
}
