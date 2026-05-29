package de.fherfurt.bravofit.storage.repositories;

import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * The MetricsRepository interface provides methods to interact with the persistence
 * layer for managing Metrics entities
 *
 * @author @ja6235fl
 */
public interface MetricsRepository extends JpaRepository<Metrics, Long>, JpaSpecificationExecutor<Metrics> {
    /**
     * Find a Metrics entity by its ID and the user who created it.
     *
     * @param id   The ID of the Metrics entity to find.
     * @param user The user who created the Metrics entity.
     * @return The found Metrics entity, or null if not found.
     */
    Metrics findByIdAndCreatedBy(Long id, User user);

    /**
     * Delete all Metrics entities that were created by a specific user.
     *
     * @param user The user whose Metrics entities should be deleted.
     */
    void deleteAllByCreatedBy(User user);
}
