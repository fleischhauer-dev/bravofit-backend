package de.fherfurt.bravofit.api.controller;

import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import de.fherfurt.bravofit.storage.models.WorkoutCreateModel;
import de.fherfurt.bravofit.storage.models.WorkoutModel;
import de.fherfurt.bravofit.storage.models.WorkoutPageModel;
import de.fherfurt.bravofit.storage.services.WorkoutService;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.WorkoutFilterParams;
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
 * REST-controller class for /workouts endpoint
 *
 * @author @ni8624sc
 */
@RestController
@RequestMapping("/workouts")
@SecurityRequirements(
        @SecurityRequirement(name = "basicAuth")
)
public class WorkoutController {
    private final WorkoutService workoutService;

    public WorkoutController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }

    /**
     * Retrieves a list of workouts based on the provided filter parameters.
     *
     * @param user         The authenticated user.
     * @param pageNumber   The page number for pagination.
     * @param pageSize     The page size for pagination.
     * @param sortBy       The field to sort by.
     * @param sortOrder    The sort order (ASC or DESC).
     * @param dateFilter   The date filter type.
     * @param date         The date value for filtering.
     * @param goal         The workout goal for filtering.
     * @param tagName      The tag name for filtering.
     * @param exerciseName The exercise name for filtering.
     * @return A ResponseEntity containing a list of WorkoutModels.
     */
    @Operation(summary = "Retrieves a list of workouts based on filtering criteria for the authenticated user",
            tags = {"Workouts"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found all workouts",
                    content = {@Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = WorkoutModel.class)))})
    })
    @GetMapping
    private ResponseEntity<List<WorkoutModel>> getAllWorkouts(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "5") int pageSize,
            @RequestParam(defaultValue = "created") String sortBy,
            @RequestParam(defaultValue = "ASC") SortOrder sortOrder,
            @RequestParam(defaultValue = "PRE") DateFilter dateFilter,
            @RequestParam(defaultValue = "0") long date,
            @RequestParam(defaultValue = "ALL") WorkoutGoal goal,
            @RequestParam(defaultValue = "") String tagName,
            @RequestParam(defaultValue = "") String exerciseName) {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(user.getUsername(), pageNumber, pageSize, sortBy, sortOrder, dateFilter, date);
        WorkoutFilterParams workoutFilterParams = new WorkoutFilterParams(goal, tagName, exerciseName);
        return workoutService.getAllWorkouts(defaultFilterParams, workoutFilterParams);
    }

    /**
     * Retrieves details of a specific workout.
     *
     * @param id   The ID of the workout to retrieve.
     * @param user The authenticated user.
     * @return A ResponseEntity containing the WorkoutPageModel for the requested workout.
     */
    @Operation(summary = "Retrieves details of a specific workout by its ID for the authenticated user",
            tags = {"Workouts"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found a workout",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = WorkoutPageModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @GetMapping("/{id}")
    private ResponseEntity<WorkoutPageModel> getWorkout(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return workoutService.getWorkout(id, user.getUsername());
    }

    /**
     * Creates a new workout.
     *
     * @param user               The authenticated user.
     * @param workoutCreateModel The workout data for creation.
     * @return A ResponseEntity containing the created WorkoutPageModel.
     */
    @Operation(summary = "Creates a new workout for the authenticated user",
            tags = {"Workouts"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Successfully created workout",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = WorkoutPageModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PostMapping()
    private ResponseEntity<WorkoutPageModel> createWorkout(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid WorkoutCreateModel workoutCreateModel
    ) {
        return workoutService.createWorkout(user.getUsername(), workoutCreateModel);
    }

    /**
     * Updates workout details.
     *
     * @param id                       The ID of the workout to update.
     * @param user                     The authenticated user.
     * @param workoutPageModelToUpdate The updated workout data.
     * @return A ResponseEntity containing the updated WorkoutPageModel.
     */
    @Operation(summary = "Updates an existing workout by its ID for the authenticated user",
            tags = {"Workouts"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated workout",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = WorkoutPageModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PutMapping("/{id}")
    private ResponseEntity<WorkoutPageModel> updateWorkout(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid WorkoutPageModel workoutPageModelToUpdate
    ) {
        return workoutService.updateWorkout(id, user.getUsername(), workoutPageModelToUpdate);
    }

    /**
     * Deletes a workout.
     *
     * @param id   The ID of the workout to delete.
     * @param user The authenticated user.
     * @return A ResponseEntity indicating the success of the deletion operation.
     */
    @Operation(summary = "Deletes a workout by its ID for the authenticated user",
            tags = {"Workouts"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted workout"),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @DeleteMapping("/{id}")
    private ResponseEntity deleteWorkout(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return workoutService.deleteWorkout(id, user.getUsername());
    }
}
