package de.fherfurt.bravofit.api.controller;

import de.fherfurt.bravofit.storage.models.TrackedWorkoutModel;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutPageModel;
import de.fherfurt.bravofit.storage.services.TrackedWorkoutService;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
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
 * REST-controller class for /tracked endpoint (TrackedWorkout)
 *
 * @author @ja6235fl
 */
@RestController
@RequestMapping("/tracked")
@SecurityRequirements(
        @SecurityRequirement(name = "basicAuth")
)
public class TrackedWorkoutController {
    private final TrackedWorkoutService trackedWorkoutService;

    public TrackedWorkoutController(TrackedWorkoutService trackedWorkoutService) {
        this.trackedWorkoutService = trackedWorkoutService;
    }

    /**
     * Retrieves a list of tracked workouts based on filtering and pagination parameters.
     *
     * @param user       The authenticated user.
     * @param pageNumber The page number for pagination.
     * @param pageSize   The number of items per page.
     * @param sortBy     The field to sort the results by.
     * @param sortOrder  The sorting order, either ASC or DESC.
     * @param workoutId  The ID of the workout to filter by.
     * @param dateFilter The filter for tracked workout dates.
     * @param date       The specific date for filtering tracked workouts.
     * @return A ResponseEntity containing a list of TrackedWorkoutModels that match the criteria.
     */
    @Operation(summary = "Retrieves a list of tracked workouts based on filtering criteria for the authenticated user",
            tags = {"Tracked"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found all the trackedWorkouts",
                    content = {@Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = TrackedWorkoutModel.class)))})
    })
    @GetMapping
    private ResponseEntity<List<TrackedWorkoutModel>> getAllTrackedWorkouts(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "5") int pageSize,
            @RequestParam(defaultValue = "created") String sortBy,
            @RequestParam(defaultValue = "DESC") SortOrder sortOrder,
            @RequestParam(defaultValue = "0") Long workoutId,
            @RequestParam(defaultValue = "PRE") DateFilter dateFilter,
            @RequestParam(defaultValue = "0") long date
    ) {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(user.getUsername(), pageNumber, pageSize, sortBy, sortOrder, dateFilter, date);
        return trackedWorkoutService.getAllTrackedWorkouts(workoutId, defaultFilterParams);
    }

    /**
     * Retrieves a specific tracked workout by its ID.
     *
     * @param trackedId The ID of the tracked workout to retrieve.
     * @param user      The authenticated user.
     * @return A ResponseEntity containing the TrackedWorkoutPageModel if found.
     */
    @Operation(summary = "Retrieves details of a specific tracked workout by its ID for the authenticated user",
            tags = {"Tracked"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found a trackedWorkout by ID",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = TrackedWorkoutPageModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @GetMapping("/{trackedId}")
    private ResponseEntity<TrackedWorkoutPageModel> getTrackedWorkout(
            @PathVariable Long trackedId,
            @AuthenticationPrincipal User user
    ) {
        return trackedWorkoutService.getTrackedWorkout(trackedId, user.getUsername());
    }

    /**
     * Updates an existing tracked workout.
     *
     * @param trackedId                       The ID of the tracked workout to update.
     * @param user                            The authenticated user.
     * @param trackedWorkoutPageModelToUpdate The tracked workout data to update.
     * @return A ResponseEntity containing the updated TrackedWorkoutPageModel.
     */
    @Operation(summary = "Updates an existing tracked workout by its ID for the authenticated user",
            tags = {"Tracked"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated the trackedWorkout",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = TrackedWorkoutPageModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PutMapping("/{trackedId}")
    private ResponseEntity<TrackedWorkoutPageModel> updateTrackedWorkout(
            @PathVariable Long trackedId,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid TrackedWorkoutPageModel trackedWorkoutPageModelToUpdate
    ) {
        return trackedWorkoutService.updateTrackedWorkout(trackedId, user.getUsername(), trackedWorkoutPageModelToUpdate);
    }

    /**
     * Deletes a tracked workout.
     *
     * @param trackedId The ID of the tracked workout to delete.
     * @param user      The authenticated user.
     * @return A ResponseEntity indicating the success of the deletion operation.
     */
    @Operation(summary = "Deletes a tracked workout by its ID for the authenticated user",
            tags = {"Tracked"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted the trackedWorkout"),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @DeleteMapping("/{trackedId}")
    private ResponseEntity deleteTrackedWorkout(
            @PathVariable Long trackedId,
            @AuthenticationPrincipal User user
    ) {
        return trackedWorkoutService.deleteTrackedWorkout(trackedId, user.getUsername());
    }
}
