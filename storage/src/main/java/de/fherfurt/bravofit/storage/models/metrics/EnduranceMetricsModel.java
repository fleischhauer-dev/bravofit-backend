package de.fherfurt.bravofit.storage.models.metrics;

import de.fherfurt.bravofit.storage.entities.metrics.EnduranceMetrics;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The `EnduranceMetricsModel` class represents a model that encapsulates information from an `EnduranceMetrics`
 * entity for presentation purposes.
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
public class EnduranceMetricsModel extends MetricsModel {
    @PositiveOrZero
    private Integer durationInMinutes;
    @PositiveOrZero
    private Integer intervals;

    public EnduranceMetricsModel(EnduranceMetrics metrics) {
        super(metrics);
        this.durationInMinutes = metrics.getDurationInMinutes();
        this.intervals = metrics.getIntervals();
    }
}
