package de.fherfurt.bravofit.storage.entities;

import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class for a tracked workout session and when it took place
 *
 * @author @ja6235fl
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class TrackedWorkout extends AbstractDatabaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Workout workout;
    @OneToMany(mappedBy = "trackedWorkout")
    @OrderColumn
    private List<Metrics> exerciseMetrics;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private long startTime;
    @Temporal(TemporalType.TIMESTAMP)
    private Long endTime;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private User createdBy;

    public TrackedWorkout(Workout workout, User createdBy) {
        super();
        this.workout = workout;
        this.exerciseMetrics = new ArrayList<>();
        this.createdBy = createdBy;
        this.startTime = System.currentTimeMillis();
        this.endTime = null;
    }

    public TrackedWorkout(Workout workout, List<Metrics> exerciseMetrics, long startTime, Long endTime, User createdBy, Long id, long created, long updated) {
        super(id, created, updated);
        this.workout = workout;
        this.exerciseMetrics = exerciseMetrics != null ? new ArrayList<>(exerciseMetrics) : new ArrayList<>();
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdBy = createdBy;
    }
}
