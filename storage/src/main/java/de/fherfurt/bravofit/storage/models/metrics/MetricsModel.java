package de.fherfurt.bravofit.storage.models.metrics;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The abstract `MetricsModel` class represents a model that encapsulates shared information from a `Metrics`
 * entity for presentation purposes of its subclasses
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "exerciseType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = EnduranceMetricsModel.class, name = "ENDURANCE"),
        @JsonSubTypes.Type(value = RepetitionMetricsModel.class, name = "REPETITION")
})
public abstract class MetricsModel {
    @Positive
    private Long id;
    @Positive
    @NotNull
    private Long exerciseId;
    @PositiveOrZero
    private Integer breakTimeInSeconds;

    public MetricsModel(Metrics metrics) {
        this.id = metrics.getId();
        this.exerciseId = metrics.getExercise().getId();
        this.breakTimeInSeconds = metrics.getBreakTimeInSeconds();
    }
}
