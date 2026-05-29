package de.fherfurt.bravofit.api.controller;

import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.services.MetricsService;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.MetricsFilterParams;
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
 * REST-controller class for /metrics endpoint
 *
 * @author @ja6235fl
 */
@RestController
@RequestMapping("/metrics")
@SecurityRequirements(
        @SecurityRequirement(name = "basicAuth")
)
public class MetricsController {
    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    /**
     * Retrieves a list of metrics based on filtering and pagination parameters.
     *
     * @param user               The authenticated user.
     * @param pageNumber         The page number for pagination.
     * @param pageSize           The number of items per page.
     * @param sortBy             The field to sort the results by.
     * @param sortOrder          The sorting order, either ASC or DESC.
     * @param dateFilter         The filter for metric creation dates.
     * @param date               The specific date for filtering metrics.
     * @param exerciseId         The ID of the associated exercise.
     * @param breakTimeInSeconds The break time in seconds.
     * @param exerciseType       The filter for exercise type.
     * @param metricsType        The filter for metric type.
     * @param durationInMinutes  The duration in minutes.
     * @param intervals          The number of intervals.
     * @param sets               The number of sets.
     * @param rep                The number of repetitions.
     * @param weight             The weight used.
     * @return A ResponseEntity containing a list of MetricsModel objects that match the criteria.
     */
    @Operation(summary = "Retrieves a list of metrics based on filtering criteria",
            tags = {"Metrics"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found all the metrics",
                    content = {@Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = MetricsModel.class)))})
    })
    @GetMapping
    private ResponseEntity<List<MetricsModel>> getAllMetrics(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "5") int pageSize,
            @RequestParam(defaultValue = "created") String sortBy,
            @RequestParam(defaultValue = "DESC") SortOrder sortOrder,
            @RequestParam(defaultValue = "PRE") DateFilter dateFilter,
            @RequestParam(defaultValue = "0") long date,
            @RequestParam(defaultValue = "0") Long exerciseId,
            @RequestParam(defaultValue = "-1") Integer breakTimeInSeconds,
            @RequestParam(defaultValue = "NO_FILTER") ExerciseType exerciseType,
            @RequestParam(defaultValue = "ALL") MetricsType metricsType,
            @RequestParam(defaultValue = "-1") Integer durationInMinutes,
            @RequestParam(defaultValue = "0") Integer intervals,
            @RequestParam(defaultValue = "0") Integer sets,
            @RequestParam(defaultValue = "0") Integer rep,
            @RequestParam(defaultValue = "-1") Float weight
    ) {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(user.getUsername(), pageNumber, pageSize, sortBy, sortOrder, dateFilter, date);
        MetricsFilterParams metricsFilterParams = new MetricsFilterParams(exerciseId, breakTimeInSeconds, exerciseType, metricsType, durationInMinutes, intervals, sets, rep, weight);
        return metricsService.getAllMetrics(defaultFilterParams, metricsFilterParams);
    }

    /**
     * Retrieves a specific metric by its ID.
     *
     * @param id   The ID of the metric to retrieve.
     * @param user The authenticated user.
     * @return A ResponseEntity containing the MetricsModel if found.
     */
    @Operation(summary = "Retrieves details of a specific metric by its ID",
            tags = {"Metrics"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found metric by ID",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = MetricsModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @GetMapping("/{id}")
    private ResponseEntity<MetricsModel> getMetrics(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return metricsService.getMetrics(id, user.getUsername());
    }

    /**
     * Updates an existing metric.
     *
     * @param id                   The ID of the metric to update.
     * @param user                 The authenticated user.
     * @param metricsModelToUpdate The metrics data to update.
     * @return A ResponseEntity containing the updated MetricsModel.
     */
    @Operation(summary = "Updates an existing metric by its ID",
            tags = {"Metrics"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated the metric",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = MetricsModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PutMapping("/{id}")
    private ResponseEntity<MetricsModel> updateMetrics(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid MetricsModel metricsModelToUpdate
    ) {
        return metricsService.updateMetrics(id, user.getUsername(), metricsModelToUpdate);
    }

    /**
     * Deletes a metric.
     *
     * @param id   The ID of the metric to delete.
     * @param user The authenticated user.
     * @return A ResponseEntity indicating the success of the deletion operation.
     */
    @Operation(summary = "Deletes a specific metric by its ID",
            tags = {"Metrics"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted the metric"),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @DeleteMapping("/{id}")
    private ResponseEntity deleteMetrics(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return metricsService.deleteMetrics(id, user.getUsername());
    }
}
