package de.fherfurt.bravofit.storage.entities;

import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class for a Workout
 *
 * @author @ni8624sc
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Workout extends AbstractDatabaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private User createdBy;
    @Column(nullable = false)
    private String name;
    private WorkoutGoal goal;
    @OneToMany(mappedBy = "workout")
    @OrderColumn
    private List<TrackedWorkout> trackedWorkouts;
    @ManyToMany
    private List<Tag> tags;
    @ManyToMany(fetch = FetchType.LAZY)
    @OrderColumn
    private List<Exercise> exerciseInOrder;
    @OneToMany(mappedBy = "workout")
    @OrderColumn
    private List<Metrics> exerciseGoals;

    public Workout(User createdBy, String name, WorkoutGoal goal, List<Tag> tags, List<Exercise> exerciseInOrder) {
        super();
        this.createdBy = createdBy;
        this.name = name;
        this.goal = goal;
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.exerciseInOrder = exerciseInOrder != null ? new ArrayList<>(exerciseInOrder) : new ArrayList<>();
        this.exerciseGoals = new ArrayList<>();
        this.trackedWorkouts = new ArrayList<>();
    }

    public Workout(Long id, long created, long updated, User createdBy, String name, WorkoutGoal goal, List<TrackedWorkout> trackedWorkouts, List<Tag> tags, List<Exercise> exerciseInOrder, List<Metrics> exerciseGoals) {
        super(id, created, updated);
        this.createdBy = createdBy;
        this.name = name;
        this.goal = goal;
        this.trackedWorkouts = trackedWorkouts != null ? new ArrayList<>(trackedWorkouts) : new ArrayList<>();
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.exerciseInOrder = exerciseInOrder != null ? new ArrayList<>(exerciseInOrder) : new ArrayList<>();
        this.exerciseGoals = exerciseGoals != null ? new ArrayList<>(exerciseGoals) : new ArrayList<>();
    }
}

