package de.fherfurt.bravofit.api.controller;

import de.fherfurt.bravofit.storage.models.TrackedWorkoutPageModel;
import de.fherfurt.bravofit.storage.models.WorkoutTrackerModel;
import de.fherfurt.bravofit.storage.services.WorkoutTrackerService;
import io.swagger.v3.oas.annotations.Operation;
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

/**
 * REST-controller class for /tracker endpoint
 *
 * @author @ja6235fl
 */
@RestController
@RequestMapping("/tracker")
@SecurityRequirements(
        @SecurityRequirement(name = "basicAuth")
)
public class WorkoutTrackerController {
    private final WorkoutTrackerService workoutTrackerService;

    public WorkoutTrackerController(WorkoutTrackerService workoutTrackerService) {
        this.workoutTrackerService = workoutTrackerService;
    }

    /**
     * Retrieves tracker details for the authenticated user.
     *
     * @param user The authenticated user.
     * @return A ResponseEntity containing the WorkoutTrackerModel for the user's workout tracking.
     */
    @Operation(summary = "Retrieves the workout tracker information for the authenticated user",
            tags = {"Tracker"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found a WorkoutTracker",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = WorkoutTrackerModel.class))})
    })
    @GetMapping
    private ResponseEntity<WorkoutTrackerModel> getWorkoutTracker(
            @AuthenticationPrincipal User user
    ) {
        return this.workoutTrackerService.getWorkoutTracker(user.getUsername());
    }

    /**
     * Updates the tracker schedule for the authenticated user.
     *
     * @param user                 The authenticated user.
     * @param trackerModelToUpdate The WorkoutTrackerModel object containing the new schedule data.
     * @return A ResponseEntity containing the updated WorkoutTrackerModel.
     */
    @Operation(summary = "Updates the workout tracker schedule for the authenticated user",
            tags = {"Tracker"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated the tracker schedule",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = WorkoutTrackerModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PutMapping
    private ResponseEntity<WorkoutTrackerModel> setWorkoutTrackerSchedule(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid WorkoutTrackerModel trackerModelToUpdate
    ) {
        return this.workoutTrackerService.setWorkoutTrackerSchedule(user.getUsername(), trackerModelToUpdate);
    }

    /**
     * Creates a workout session for the authenticated user.
     *
     * @param user      The authenticated user.
     * @param workoutId The ID of the workout for which to create the session.
     * @return A ResponseEntity containing the created TrackedWorkoutPageModel.
     */
    @Operation(summary = " Creates a new tracked workout session for the authenticated user",
            tags = {"Tracker"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Successfully created workout session",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = TrackedWorkoutPageModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PostMapping("/tracked/{workoutId}")
    private ResponseEntity<TrackedWorkoutPageModel> createTrackedWorkout(
            @AuthenticationPrincipal User user,
            @PathVariable Long workoutId
    ) {
        return this.workoutTrackerService.createTrackedWorkout(user.getUsername(), workoutId);
    }

    /**
     * Ends a workout session for the authenticated user.
     *
     * @param user                            The authenticated user.
     * @param trackedWorkoutPageModelToUpdate The TrackedWorkoutPageModel containing updated session data.
     * @return A ResponseEntity containing the updated WorkoutTrackerModel object.
     */
    @Operation(summary = "Ends a tracked workout session for the authenticated user",
            tags = {"Tracker"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully ended workout session",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = WorkoutTrackerModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PutMapping("/tracked")
    private ResponseEntity<WorkoutTrackerModel> endTrackedWorkout(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid TrackedWorkoutPageModel trackedWorkoutPageModelToUpdate
    ) {
        return this.workoutTrackerService.endTrackedWorkout(user.getUsername(), trackedWorkoutPageModelToUpdate);
    }
}
