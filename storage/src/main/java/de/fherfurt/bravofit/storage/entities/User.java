package de.fherfurt.bravofit.storage.entities;

import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class for a User
 *
 * @author @em4167al
 */
@Getter
@Setter
@NoArgsConstructor
@Entity(name = "Users")
public class User extends AbstractDatabaseEntity {
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private boolean activeFlag;
    @Temporal(TemporalType.TIMESTAMP)
    private long lastLogin;
    @OneToMany(mappedBy = "createdBy")
    private List<Tag> tagList;
    @OneToMany(mappedBy = "createdBy")
    private List<Exercise> exerciseList;
    @OneToMany(mappedBy = "createdBy")
    private List<Workout> workoutList;
    @OneToMany(mappedBy = "createdBy")
    private List<TrackedWorkout> trackedWorkoutList;
    @OneToMany(mappedBy = "createdBy")
    private List<Metrics> metricsList;
    @OneToOne(mappedBy = "createdBy", fetch = FetchType.LAZY)
    private WorkoutTracker workoutTracker;

    public User(Long id, long created, long updated, String email, String password, boolean activeFlag, long lastLogin, List<Tag> tagList, List<Exercise> exerciseList, List<Workout> workoutList, List<TrackedWorkout> trackedWorkoutList, List<Metrics> metricsList, WorkoutTracker workoutTracker) {
        super(id, created, updated);
        this.email = email;
        this.password = password;
        this.activeFlag = activeFlag;
        this.lastLogin = lastLogin;
        this.tagList = tagList != null ? new ArrayList<>(tagList) : new ArrayList<>();
        this.exerciseList = exerciseList != null ? new ArrayList<>(exerciseList) : new ArrayList<>();
        this.workoutList = workoutList != null ? new ArrayList<>(workoutList) : new ArrayList<>();
        this.trackedWorkoutList = trackedWorkoutList != null ? new ArrayList<>(trackedWorkoutList) : new ArrayList<>();
        this.metricsList = metricsList != null ? new ArrayList<>(metricsList) : new ArrayList<>();
        this.workoutTracker = workoutTracker;
    }

    public User(String email, String password) {
        super();
        this.email = email;
        this.password = password;
        this.activeFlag = true;
        this.lastLogin = System.currentTimeMillis();
        this.tagList = new ArrayList<>();
        this.exerciseList = new ArrayList<>();
        this.workoutList = new ArrayList<>();
        this.trackedWorkoutList = new ArrayList<>();
        this.metricsList = new ArrayList<>();
        this.workoutTracker = null;
    }
}

