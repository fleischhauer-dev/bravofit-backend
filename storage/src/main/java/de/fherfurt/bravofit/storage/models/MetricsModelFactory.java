package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.metrics.EnduranceMetrics;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.entities.metrics.RepetitionMetrics;
import de.fherfurt.bravofit.storage.models.metrics.EnduranceMetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.RepetitionMetricsModel;

/**
 * The MetricsModelFactory class provides a static method to create MetricsModel subclasses based on the given Metrics entity subclass
 *
 * @author @ja6235fl
 */
public class MetricsModelFactory {
    /**
     * Creates MetricsModel based on Metrics
     *
     * @param metrics existing Metrics from database
     * @return MetricsModel for Metrics
     */
    public static MetricsModel createMetricsModel(Metrics metrics) {
        if (metrics instanceof EnduranceMetrics) {
            return new EnduranceMetricsModel((EnduranceMetrics) metrics);
        } else {
            return new RepetitionMetricsModel((RepetitionMetrics) metrics);
        }
    }
}
