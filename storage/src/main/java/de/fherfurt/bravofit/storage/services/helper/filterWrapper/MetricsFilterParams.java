package de.fherfurt.bravofit.storage.services.helper.filterWrapper;

import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * A data class representing filtering parameters for querying metrics
 *
 * @author @ja6235fl
 */
@Getter
@AllArgsConstructor
public class MetricsFilterParams {
    private Long exerciseId;
    private Integer breakTimeInSeconds;
    private ExerciseType exerciseType;
    private MetricsType metricsType;
    private Integer durationInMinutes;
    private Integer intervals;
    private Integer sets;
    private Integer rep;
    private Float weight;
}
