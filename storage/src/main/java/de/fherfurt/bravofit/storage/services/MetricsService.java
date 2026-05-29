package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.entities.MetricsFactory;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.MetricsModelFactory;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.repositories.MetricsRepository;
import de.fherfurt.bravofit.storage.repositories.UserRepository;
import de.fherfurt.bravofit.storage.services.helper.PaginationHelper;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.MetricsFilterParams;
import de.fherfurt.bravofit.storage.services.helper.specifications.DefaultSpecifications;
import de.fherfurt.bravofit.storage.services.helper.specifications.MetricsSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service class for managing and interacting with metrics data.
 *
 * @author @ja6235fl
 */
@Service
public class MetricsService {
    private final MetricsRepository metricsRepository;
    private final UserRepository userRepository;

    public MetricsService(MetricsRepository metricsRepository, UserRepository userRepository) {
        this.metricsRepository = metricsRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retrieves a list of metrics based on the provided filters and paging parameters.
     *
     * @param defaultFilterParams The default filter parameters for pagination and sorting.
     * @param metricsFilterParams The specific filter parameters for metrics.
     * @return A ResponseEntity containing a list of MetricsModel objects with status code ok.
     */
    public ResponseEntity<List<MetricsModel>> getAllMetrics(DefaultFilterParams defaultFilterParams, MetricsFilterParams metricsFilterParams) {
        Pageable pageable = PaginationHelper.createPageable(
                defaultFilterParams.getPageNumber(),
                defaultFilterParams.getPageSize(),
                defaultFilterParams.getSortBy(),
                defaultFilterParams.getSortOder());
        ExerciseType exerciseType = metricsFilterParams.getExerciseType();
        Specification<Metrics> filter = Specification
                .where(MetricsSpecifications.withExerciseId(metricsFilterParams.getExerciseId()))
                .and(DefaultSpecifications.withDateFilter(defaultFilterParams.getDateFilter(), defaultFilterParams.getDate()))
                .and(DefaultSpecifications.withCreatedByEmail(defaultFilterParams.getEmail()))
                .and(MetricsSpecifications.withBreakTimeInSeconds(metricsFilterParams.getBreakTimeInSeconds()))
                .and(MetricsSpecifications.withExerciseType(exerciseType))
                .and(MetricsSpecifications.withMetricsType(metricsFilterParams.getMetricsType()))
                .and(MetricsSpecifications.withDurationInMinutes(exerciseType, metricsFilterParams.getDurationInMinutes()))
                .and(MetricsSpecifications.withIntervals(exerciseType, metricsFilterParams.getIntervals()))
                .and(MetricsSpecifications.withSets(exerciseType, metricsFilterParams.getSets()))
                .and(MetricsSpecifications.withRepsIncludes(exerciseType, metricsFilterParams.getRep()))
                .and(MetricsSpecifications.withWeightsIncludes(exerciseType, metricsFilterParams.getWeight()));
        Page<Metrics> metricsListFromDb = metricsRepository.findAll(filter, pageable);
        List<MetricsModel> metricsModels = new ArrayList<>();
        if (!metricsListFromDb.isEmpty()) {
            for (Metrics metrics : metricsListFromDb) {
                MetricsModel metricsModel = MetricsModelFactory.createMetricsModel(metrics);
                metricsModels.add(metricsModel);
            }
        }
        return ResponseEntity
                .ok()
                .body(metricsModels);
    }

    /**
     * Retrieves a single metric by its ID and the associated user's email.
     *
     * @param id    The ID of the metric to retrieve.
     * @param email The email of the user associated with the metric.
     * @return A ResponseEntity containing the requested MetricsModel with status code ok if the exercise exists, otherwise status code bad request.
     */
    public ResponseEntity<MetricsModel> getMetrics(Long id, String email) {
        User user = userRepository.findByEmail(email);
        Metrics metricsFromDb = metricsRepository.findByIdAndCreatedBy(id, user);
        if (metricsFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        MetricsModel metricsModel = MetricsModelFactory.createMetricsModel(metricsFromDb);
        return ResponseEntity
                .ok()
                .body(metricsModel);
    }

    /**
     * Updates an existing metric for the specified user.
     *
     * @param id                   The ID of the metric to update.
     * @param email                The email of the user associated with the metric.
     * @param metricsModelToUpdate The metrics data to update.
     * @return A ResponseEntity containing the updated MetricsModel with status code ok if the exercise exists, otherwise status code bad request.
     */
    public ResponseEntity<MetricsModel> updateMetrics(Long id, String email, MetricsModel metricsModelToUpdate) {
        User user = userRepository.findByEmail(email);
        Metrics metricsFromDb = metricsRepository.findByIdAndCreatedBy(id, user);
        if (metricsFromDb == null || (!Objects.equals(id, metricsModelToUpdate.getId()))) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        Metrics metrics = MetricsFactory.createMetricsFromModel(metricsModelToUpdate, metricsFromDb);
        Metrics updatedMetrics = metricsRepository.saveAndFlush(metrics);

        return ResponseEntity
                .ok()
                .body(MetricsModelFactory.createMetricsModel(updatedMetrics));
    }

    /**
     * Deletes a metric owned by the specified user.
     *
     * @param id    The ID of the metric to delete.
     * @param email The email of the user associated with the metric.
     * @return A ResponseEntity with status code ok if the metric exists, otherwise status code bad request.
     */
    public ResponseEntity deleteMetrics(Long id, String email) {
        User user = userRepository.findByEmail(email);
        Metrics metricsFromDb = metricsRepository.findByIdAndCreatedBy(id, user);
        if (metricsFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        metricsRepository.delete(metricsFromDb);
        return ResponseEntity
                .ok()
                .build();
    }
}
