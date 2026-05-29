package de.fherfurt.bravofit.storage.repositories;

import de.fherfurt.bravofit.storage.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * The UserRepository interface provides methods to interact with the persistence
 * layer for managing User entities
 *
 * @author @em4167al
 */
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Find a User entity by its email address.
     *
     * @param email The email address of the User entity to find.
     * @return The found User entity, or null if not found.
     */
    User findByEmail(String email);

    /**
     * Delete a User entity by its email address.
     *
     * @param email The email address of the User entity to delete.
     */
    void deleteByEmail(String email);
}
