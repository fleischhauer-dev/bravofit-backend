package de.fherfurt.bravofit.storage.models.metrics;

import de.fherfurt.bravofit.storage.entities.metrics.RepetitionMetrics;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * The `RepetitionMetricsModel` class represents a model that encapsulates information from an `RepetitionMetrics`
 * entity for presentation purposes
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
public class RepetitionMetricsModel extends MetricsModel {
    @PositiveOrZero
    private Integer sets;
    private List<Integer> reps;
    private List<Float> weightsInKg;

    public RepetitionMetricsModel(RepetitionMetrics metrics) {
        super(metrics);
        this.sets = metrics.getSets();
        this.reps = metrics.getReps() != null ? new ArrayList<>(metrics.getReps()) : new ArrayList<>();
        this.weightsInKg = metrics.getWeightsInKg() != null ? new ArrayList<>(metrics.getWeightsInKg()) : new ArrayList<>();
    }
}
