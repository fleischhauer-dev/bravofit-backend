package de.fherfurt.bravofit.storage.services.helper;

import de.fherfurt.bravofit.storage.entities.MetricsFactory;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.repositories.MetricsRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Helper class with Metrics related methods for multiple services
 *
 * @author @ja6235fl
 */
@Component
public class MetricsServiceHelper {
    private final MetricsRepository metricsRepository;

    public MetricsServiceHelper(MetricsRepository metricsRepository) {
        this.metricsRepository = metricsRepository;
    }

    /**
     * Deletes metrics that have been removed from the updated list.
     *
     * @param metricsFromDb   The list of metrics from the database.
     * @param metricsToUpdate The list of metrics to update.
     */
    public void deleteRemovedMetrics(List<Metrics> metricsFromDb, List<MetricsModel> metricsToUpdate) {
        List<Long> removedMetricsIds = metricsFromDb.stream()
                .map(Metrics::getId)
                .filter(id -> metricsToUpdate.stream()
                        .noneMatch(model -> model.getId().equals(id)))
                .collect(Collectors.toList());

        metricsRepository.deleteAllById(removedMetricsIds);
    }

    /**
     * Updates metrics based on the provided metrics models.
     *
     * @param metricsModelsToUpdate The list of metrics models to update.
     * @return The list of updated metrics or null in case of duplicate IDs
     */
    public List<Metrics> updateMetricsList(List<MetricsModel> metricsModelsToUpdate) {
        ArrayList<Metrics> metricsToUpdate = new ArrayList<>();
        List<Long> metricsToUpdateIds = metricsModelsToUpdate
                .stream()
                .map(MetricsModel::getId)
                .collect(Collectors.toList());
        if (hasDuplicateId(metricsToUpdateIds)) {
            return null;
        }
        List<Metrics> metricsListFromDb = metricsRepository.findAllById(metricsToUpdateIds);
        for (int i = 0; i < metricsModelsToUpdate.size(); i++) {
            MetricsModel metricsModel = metricsModelsToUpdate.get(i);
            Metrics metricsFromDb = metricsListFromDb.get(i);
            Metrics metrics = MetricsFactory.createMetricsFromModel(metricsModel, metricsFromDb);
            metricsToUpdate.add(metrics);
        }
        return metricsRepository.saveAllAndFlush(metricsToUpdate);
    }

    /**
     * Checks List of IDs for duplicates
     *
     * @param list List of IDs
     * @return boolean true if duplicate, else false
     */
    private boolean hasDuplicateId(List<Long> list) {
        Set<Long> set = new HashSet<>();
        for (Long id : list) {
            if (!set.add(id)) {
                return true;
            }
        }
        return false;
    }
}
