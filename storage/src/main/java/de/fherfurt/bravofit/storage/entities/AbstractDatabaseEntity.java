package de.fherfurt.bravofit.storage.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Abstract class to hold common database properties for entities to inherit
 *
 * @author @ja6235fl
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
public abstract class AbstractDatabaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;
    @Temporal(TemporalType.TIMESTAMP)
    protected long created;
    @Temporal(TemporalType.TIMESTAMP)
    protected long updated;

    /**
     * Sets created and updated before entity is persisted
     */
    @PrePersist
    public void onCreate() {
        created = System.currentTimeMillis();
        updated = created;
    }

    /**
     * Updates updated before persisting change on entity
     */
    @PreUpdate
    public void onUpdate() {
        updated = System.currentTimeMillis();
    }
}
