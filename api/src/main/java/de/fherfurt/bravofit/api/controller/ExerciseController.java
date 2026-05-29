package de.fherfurt.bravofit.api.controller;

import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import de.fherfurt.bravofit.storage.models.ExerciseCreateModel;
import de.fherfurt.bravofit.storage.models.ExerciseModel;
import de.fherfurt.bravofit.storage.services.ExerciseService;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.ExerciseFilterParams;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-controller class for /exercises endpoint
 *
 * @author @ni8624sc
 */
@RestController
@RequestMapping("/exercises")
@SecurityRequirements(
        @SecurityRequirement(name = "basicAuth")
)
public class ExerciseController {
    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    /**
     * Retrieves a list of exercises based on filtering and pagination parameters.
     *
     * @param user              The authenticated user.
     * @param pageNumber        The page number for pagination.
     * @param pageSize          The number of items per page.
     * @param sortBy            The field to sort the results by.
     * @param sortOrder         The sorting order, either ASC or DESC.
     * @param dateFilter        The filter for exercise creation dates.
     * @param date              The specific date for filtering exercises.
     * @param difficulty        The filter for exercise difficulty.
     * @param exerciseExecution The filter for exercise execution type.
     * @param type              The filter for exercise type.
     * @param muscle            The filter for exercise muscle target.
     * @param tagName           The filter for exercise tag name.
     * @return A ResponseEntity containing a list of ExerciseModels that match the criteria.
     */
    @Operation(
            summary = "Retrieves a list of exercises based on filtering criteria for the authenticated user",
            tags = {"Exercises"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found all the exercises",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ExerciseModel.class))))
    })
    @GetMapping
    private ResponseEntity<List<ExerciseModel>> getAllExercises(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "5") int pageSize,
            @RequestParam(defaultValue = "created") String sortBy,
            @RequestParam(defaultValue = "ASC") SortOrder sortOrder,
            @RequestParam(defaultValue = "PRE") DateFilter dateFilter,
            @RequestParam(defaultValue = "0") long date,
            @RequestParam(defaultValue = "ALL") ExerciseDifficulty difficulty,
            @RequestParam(defaultValue = "ALL") ExerciseExecution exerciseExecution,
            @RequestParam(defaultValue = "NO_FILTER") ExerciseType type,
            @RequestParam(defaultValue = "ALL") Muscle muscle,
            @RequestParam(defaultValue = "") String tagName) {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(user.getUsername(), pageNumber, pageSize, sortBy, sortOrder, dateFilter, date);
        ExerciseFilterParams exerciseFilterParams = new ExerciseFilterParams(difficulty, exerciseExecution, type, muscle, tagName);
        return exerciseService.getAllExercises(defaultFilterParams, exerciseFilterParams);
    }

    /**
     * Retrieves a specific exercise by its ID.
     *
     * @param id   The ID of the exercise to retrieve.
     * @param user The authenticated user.
     * @return A ResponseEntity containing the ExerciseModel if found.
     */
    @Operation(summary = "Retrieves details of a specific exercise by its ID for the authenticated user",
            tags = {"Exercises"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found an exercise",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = ExerciseModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @GetMapping("/{id}")
    private ResponseEntity<ExerciseModel> getExercise(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return exerciseService.getExercise(id, user.getUsername());
    }

    /**
     * Creates a new exercise.
     *
     * @param user                The authenticated user.
     * @param exerciseCreateModel The exercise data for creation.
     * @return A ResponseEntity containing the created ExerciseModel.
     */
    @Operation(summary = "Create a new exercise",
            tags = {"Exercises"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Successfully created an exercise",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = ExerciseModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PostMapping
    private ResponseEntity<ExerciseModel> createExercise(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid ExerciseCreateModel exerciseCreateModel
    ) {
        return exerciseService.createExercise(user.getUsername(), exerciseCreateModel);
    }

    /**
     * Updates an existing exercise.
     *
     * @param id                    The ID of the exercise to update.
     * @param user                  The authenticated user.
     * @param exerciseModelToUpdate The updated exercise data.
     * @return A ResponseEntity containing the updated ExerciseModel.
     */
    @Operation(summary = "Updates an existing exercise by its ID for the authenticated user",
            tags = {"Exercises"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated an exercise",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = ExerciseModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PutMapping("/{id}")
    private ResponseEntity<ExerciseModel> updateExercise(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid ExerciseModel exerciseModelToUpdate
    ) {
        return exerciseService.updateExercise(id, user.getUsername(), exerciseModelToUpdate);
    }

    /**
     * Deletes an exercise.
     *
     * @param id   The ID of the exercise to delete.
     * @param user The authenticated user.
     * @return A ResponseEntity indicating the success of the deletion operation.
     */
    @Operation(summary = "Deletes a specific exercise by its ID for the authenticated user",
            tags = {"Exercises"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted an exercise"),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @DeleteMapping("/{id}")
    private ResponseEntity deleteExercise(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return exerciseService.deleteExercise(id, user.getUsername());
    }
}
