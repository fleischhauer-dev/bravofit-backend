package de.fherfurt.bravofit.storage.entities;

import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class for an Exercise
 *
 * @author @ni8624sc
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Exercise extends AbstractDatabaseEntity {
    @JoinColumn(nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private User createdBy;
    @Column(nullable = false)
    private String name;
    private String description;
    @ElementCollection
    @OrderColumn
    private List<String> steps;
    private ExerciseDifficulty difficulty;
    private ExerciseExecution exerciseExecution;
    @Column(nullable = false)
    private ExerciseType type;
    @ElementCollection
    private List<Muscle> muscles;
    @ManyToMany
    private List<Tag> tags;
    @OneToMany(mappedBy = "exercise")
    private List<Metrics> metricsList;
    @ManyToMany(mappedBy = "exerciseInOrder")
    private List<Workout> workoutList;

    public Exercise(Long id, long created, long updated, User createdBy, String name, String description, List<String> steps, ExerciseDifficulty difficulty, ExerciseExecution exerciseExecution, ExerciseType type, List<Muscle> muscles, List<Tag> tags, List<Metrics> metricsList, List<Workout> workoutList) {
        super(id, created, updated);
        this.createdBy = createdBy;
        this.name = name;
        this.description = description;
        this.steps = steps != null ? new ArrayList<>(steps) : new ArrayList<>();
        this.difficulty = difficulty;
        this.exerciseExecution = exerciseExecution;
        this.type = type;
        this.muscles = muscles != null ? new ArrayList<>(muscles) : new ArrayList<>();
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.metricsList = metricsList != null ? new ArrayList<>(metricsList) : new ArrayList<>();
        this.workoutList = workoutList != null ? new ArrayList<>(workoutList) : new ArrayList<>();
    }

    public Exercise(User createdBy, String name, String description, List<String> steps, ExerciseDifficulty difficulty, ExerciseExecution exerciseExecution, ExerciseType type, List<Muscle> muscles, List<Tag> tags) {
        super();
        this.createdBy = createdBy;
        this.name = name;
        this.description = description;
        this.steps = steps != null ? new ArrayList<>(steps) : new ArrayList<>();
        this.difficulty = difficulty;
        this.exerciseExecution = exerciseExecution;
        this.type = type;
        this.muscles = muscles != null ? new ArrayList<>(muscles) : new ArrayList<>();
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.metricsList = new ArrayList<>();
        this.workoutList = new ArrayList<>();
    }
}
