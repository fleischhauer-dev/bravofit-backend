package de.fherfurt.bravofit.storage.repositories;

import de.fherfurt.bravofit.storage.entities.Tag;
import de.fherfurt.bravofit.storage.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * The TagRepository interface provides methods to interact with the persistence
 * layer for managing Tag entities
 *
 * @author @em4167al
 */
public interface TagRepository extends JpaRepository<Tag, Long>, JpaSpecificationExecutor<Tag> {
    /**
     * Find a Tag entity by its ID and the user who created it.
     *
     * @param id   The ID of the Tag entity to find.
     * @param user The user who created the Tag entity.
     * @return The found Tag entity, or null if not found.
     */
    Tag findByIdAndCreatedBy(Long id, User user);

    /**
     * Delete all Tag entities that were created by a specific user.
     *
     * @param user The user whose Tag entities should be deleted.
     */
    void deleteAllByCreatedBy(User user);
}
