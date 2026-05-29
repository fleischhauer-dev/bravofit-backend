package de.fherfurt.bravofit.storage.services.helper.filterWrapper;

import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * A data class representing filtering parameters for querying exercises
 *
 * @author @ni8624sc
 */
@Getter
@AllArgsConstructor
public class ExerciseFilterParams {
    private ExerciseDifficulty difficulty;
    private ExerciseExecution exerciseExecution;
    private ExerciseType type;
    private Muscle muscle;
    private String tagName;
}
