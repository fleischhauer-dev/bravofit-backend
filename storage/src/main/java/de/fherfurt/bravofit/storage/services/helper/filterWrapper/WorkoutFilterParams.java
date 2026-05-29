package de.fherfurt.bravofit.storage.services.helper.filterWrapper;

import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * A data class representing filtering parameters for querying workouts
 *
 * @author @ni8624sc
 */
@Getter
@AllArgsConstructor
public class WorkoutFilterParams {
    private WorkoutGoal goal;
    private String tagName;
    private String exerciseName;
}
