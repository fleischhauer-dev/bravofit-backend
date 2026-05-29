package de.fherfurt.bravofit.storage.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class for a Tag to categorize workouts and exercises
 *
 * @author @em4167al
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Tag extends AbstractDatabaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private User createdBy;
    @Column(nullable = false)
    private String name;
    @ManyToMany(mappedBy = "tags")
    private List<Exercise> exerciseList;
    @ManyToMany(mappedBy = "tags")
    private List<Workout> workoutList;

    public Tag(User createdBy, String name) {
        super();
        this.createdBy = createdBy;
        this.name = name;
        this.exerciseList = new ArrayList<>();
        this.workoutList = new ArrayList<>();
    }

    public Tag(Long id, long created, long updated, User createdBy, String name, List<Exercise> exerciseList, List<Workout> workoutList) {
        super(id, created, updated);
        this.createdBy = createdBy;
        this.name = name;
        this.exerciseList = exerciseList != null ? new ArrayList<>(exerciseList) : new ArrayList<>();
        this.workoutList = workoutList != null ? new ArrayList<>(workoutList) : new ArrayList<>();
    }
}
