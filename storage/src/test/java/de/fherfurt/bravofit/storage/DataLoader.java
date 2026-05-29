package de.fherfurt.bravofit.storage;

import de.fherfurt.bravofit.storage.entities.*;
import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import de.fherfurt.bravofit.storage.entities.metrics.EnduranceMetrics;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.entities.metrics.RepetitionMetrics;
import de.fherfurt.bravofit.storage.repositories.*;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Getter
public class DataLoader {
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final MetricsRepository metricsRepository;
    private final TagRepository tagRepository;
    private final TrackedWorkoutRepository trackedWorkoutRepository;
    private final WorkoutRepository workoutRepository;
    private final WorkoutTrackerRepository workoutTrackerRepository;
    private final long createdPre2 = 1683726064;
    private final long createdPre1 = 1686404464;
    private final long createdMiddle = 1688996464;
    private final long createdPost1 = 1691674864;
    private final long createdPost2 = 1694353264;
    private User user1;
    private User user2;
    private WorkoutTracker workoutTracker1;
    private WorkoutTracker workoutTracker2;
    private Exercise exercise1;
    private Exercise exercise2;
    private Tag tag1;
    private Tag tag2;
    private Workout workout1;
    private Workout workout2;
    private Metrics goal1;
    private Metrics goal2;
    private TrackedWorkout trackedWorkout1;
    private TrackedWorkout trackedWorkout2;
    private TrackedWorkout trackedWorkout3;
    private TrackedWorkout trackedWorkout4;
    private Metrics metrics1;
    private Metrics metrics2;
    private Metrics queryMetric;

    public DataLoader(UserRepository userRepository, ExerciseRepository exerciseRepository, MetricsRepository metricsRepository, TagRepository tagRepository, TrackedWorkoutRepository trackedWorkoutRepository, WorkoutRepository workoutRepository, WorkoutTrackerRepository workoutTrackerRepository) {
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
        this.metricsRepository = metricsRepository;
        this.tagRepository = tagRepository;
        this.trackedWorkoutRepository = trackedWorkoutRepository;
        this.workoutRepository = workoutRepository;
        this.workoutTrackerRepository = workoutTrackerRepository;
    }

    public void fillAll() {
        List<User> user = userRepository.findAll();
        if (user.isEmpty()) {
            loadUsers();
            loadWorkoutTrackers();
            loadTags();
            loadExercises();
            loadWorkouts();
            loadGoals();
            loadTrackedWorkouts();
            loadMetrics();
        }
    }

    public void clearAll() {
        workoutTrackerRepository.deleteAll();
        metricsRepository.deleteAll();
        trackedWorkoutRepository.deleteAll();
        workoutRepository.deleteAll();
        exerciseRepository.deleteAll();
        tagRepository.deleteAll();
        userRepository.deleteAll();
    }

    private void loadUsers() {
        User user = new User("alice@example.com", "password");
        User user0 = new User("bob@example.com", "password");

        List<User> users = new ArrayList<>(List.of(user, user0));
        userRepository.saveAllAndFlush(users);
        user1 = users.get(0);
        user2 = users.get(1);
    }

    private void loadWorkoutTrackers() {
        WorkoutTracker workoutTracker = new WorkoutTracker(user1);
        WorkoutTracker workoutTracker0 = new WorkoutTracker(user2);

        List<WorkoutTracker> workoutTrackers = new ArrayList<>(List.of(workoutTracker, workoutTracker0));
        workoutTrackerRepository.saveAllAndFlush(workoutTrackers);
        workoutTracker1 = workoutTrackers.get(0);
        workoutTracker2 = workoutTrackers.get(1);
    }

    private void loadExercises() {
        ArrayList<Tag> tags = new ArrayList<>(List.of(tag1, tag2));
        ArrayList<String> steps = new ArrayList<>(List.of("push", "pull"));
        ArrayList<Muscle> muscles = new ArrayList<>(List.of(Muscle.ABDOMINALS, Muscle.BICEPS));

        Exercise exercise = new Exercise(user1, "e1", "dev", steps, ExerciseDifficulty.BEGINNER,
                ExerciseExecution.BAND, ExerciseType.ENDURANCE, muscles, tags);

        tags.remove(tag2);
        steps.remove(1);
        muscles.remove(1);

        Exercise exercise0 = new Exercise(user1, "e2", "pro", steps, ExerciseDifficulty.INTERMEDIATE,
                ExerciseExecution.BARBELL, ExerciseType.REPETITION, muscles, tags);

        List<Exercise> exercises = new ArrayList<>(List.of(exercise, exercise0));
        exerciseRepository.saveAllAndFlush(exercises);
        exercise1 = exercises.get(0);
        exercise2 = exercises.get(1);
    }

    private Metrics createEnduranceGoal() {
        EnduranceMetrics goal = (EnduranceMetrics) MetricsFactory.createNewMetricsForWorkout(exercise1, workout1, user1);
        goal.setBreakTimeInSeconds(1);
        goal.setDurationInMinutes(1);
        goal.setIntervals(1);
        return goal;
    }

    private Metrics createRepetitionGoal() {
        RepetitionMetrics goal0 = (RepetitionMetrics) MetricsFactory.createNewMetricsForWorkout(exercise2, workout1, user1);

        ArrayList<Integer> reps = new ArrayList<>(List.of(1, 2));
        ArrayList<Float> weights = new ArrayList<>(List.of(1f, 2f));

        goal0.setBreakTimeInSeconds(2);
        goal0.setSets(1);
        goal0.setReps(reps);
        goal0.setWeightsInKg(weights);
        return goal0;
    }

    private void setGoalsCreated(List<Metrics> goals) {
        long created = createdMiddle;
        goals.get(0).setCreated(created);
        created++;
        goals.get(1).setCreated(created);
    }

    private void loadGoals() {
        Metrics goal = createEnduranceGoal();
        Metrics goal0 = createRepetitionGoal();

        ArrayList<Metrics> goals = new ArrayList<>(List.of(goal, goal0));
        metricsRepository.saveAllAndFlush(goals);

        setGoalsCreated(goals);

        metricsRepository.saveAllAndFlush(goals);
        goal1 = goals.get(0);
        goal2 = goals.get(1);

        addGoalsToWorkouts();
    }

    private void addGoalsToWorkouts() {
        workout1.getExerciseGoals().add(goal1);
        workout1.getExerciseGoals().add(goal2);
        workout2.getExerciseGoals().add(goal1);

        List<Workout> workouts = new ArrayList<>(List.of(workout1, workout2));
        workoutRepository.saveAllAndFlush(workouts);
        workout1 = workouts.get(0);
        workout2 = workouts.get(1);
    }

    private void makeAndAddQueryMetric(TrackedWorkout trackedWorkout) {
        EnduranceMetrics queryMetrics = new EnduranceMetrics(exercise1, MetricsType.TRACKED, trackedWorkout, null, user1);
        queryMetrics.setBreakTimeInSeconds(99);
        queryMetrics.setDurationInMinutes(128);
        queryMetrics.setIntervals(22);
        queryMetric = metricsRepository.saveAndFlush(queryMetrics);
        queryMetric.setCreated(createdMiddle);
        queryMetric = metricsRepository.saveAndFlush(queryMetric);
        trackedWorkout.getExerciseMetrics().add(queryMetric);
    }

    private EnduranceMetrics createEnduranceMetrics(Exercise exercise, TrackedWorkout trackedWorkout, int value) {
        EnduranceMetrics metrics = new EnduranceMetrics(exercise, MetricsType.TRACKED, trackedWorkout, null, user1);
        metrics.setBreakTimeInSeconds(value);
        metrics.setDurationInMinutes(value);
        metrics.setIntervals(value);
        return metrics;
    }

    private RepetitionMetrics createRepetitionMetrics(Exercise exercise, TrackedWorkout trackedWorkout, int value) {
        RepetitionMetrics metrics = new RepetitionMetrics(exercise, MetricsType.TRACKED, trackedWorkout, null, user1);
        metrics.setBreakTimeInSeconds(value);
        metrics.setSets(value);

        ArrayList<Integer> reps = new ArrayList<>();
        reps.add(value + 1);
        reps.add(value + 2);

        ArrayList<Float> weights = new ArrayList<>();
        weights.add((float) value);
        weights.add((float) value);

        metrics.setReps(reps);
        metrics.setWeightsInKg(weights);
        return metrics;
    }

    private long getCreated(int index) {
        long setCreated;
        switch (index) {
            case 0:
                setCreated = createdPre2;
                break;
            case 1:
                setCreated = createdPre1;
                break;
            case 2:
                setCreated = createdPost1;
                break;
            case 3:
                setCreated = createdPost2;
                break;
            default:
                setCreated = createdMiddle;
        }
        return setCreated;
    }

    private void loadMetrics() {
        List<TrackedWorkout> trackedWorkouts = new ArrayList<>(List.of(
                trackedWorkout1,
                trackedWorkout2,
                trackedWorkout3,
                trackedWorkout4
        ));
        for (int i = 0; i < trackedWorkouts.size(); i++) {
            TrackedWorkout trackedWorkout = trackedWorkouts.get(i);

            if (i == 0) {
                makeAndAddQueryMetric(trackedWorkout);
            }

            int testValue = i * i + 1;

            EnduranceMetrics metrics = createEnduranceMetrics(exercise1, trackedWorkout, testValue);
            RepetitionMetrics metrics0 = createRepetitionMetrics(exercise2, trackedWorkout, testValue);

            ArrayList<Metrics> metricsArrayList = new ArrayList<>(List.of(metrics, metrics0));
            metricsRepository.saveAllAndFlush(metricsArrayList);

            long setCreated = getCreated(i);

            trackedWorkout.setCreated(setCreated);
            metricsArrayList.get(0).setCreated(setCreated);
            setCreated = setCreated + 1;
            metricsArrayList.get(1).setCreated(setCreated);

            metricsRepository.saveAllAndFlush(metricsArrayList);

            trackedWorkout.getExerciseMetrics().add(metrics);
            trackedWorkout.getExerciseMetrics().add(metrics0);
            trackedWorkout = trackedWorkoutRepository.saveAndFlush(trackedWorkout);
            setTrackedWorkout(trackedWorkout, i);

            if (i == 0) {
                metrics1 = metricsArrayList.get(0);
                metrics2 = metricsArrayList.get(1);
            }
        }
    }

    private void setTrackedWorkout(TrackedWorkout trackedWorkout, int index) {
        switch (index) {
            case 0:
                trackedWorkout1 = trackedWorkout;
                break;
            case 1:
                trackedWorkout2 = trackedWorkout;
                break;
            case 2:
                trackedWorkout3 = trackedWorkout;
                break;
            case 3:
                trackedWorkout4 = trackedWorkout;
                break;
        }
    }

    private void loadTags() {
        Tag tag = new Tag(user1, "test");
        Tag tag0 = new Tag(user1, "testMe");

        List<Tag> tags = new ArrayList<>(List.of(tag, tag0));
        tagRepository.saveAllAndFlush(tags);
        tag1 = tags.get(0);
        tag2 = tags.get(1);
    }


    private void loadTrackedWorkouts() {
        List<TrackedWorkout> trackedWorkouts = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            trackedWorkouts.add(createTrackedForWorkout(i));
        }
        trackedWorkoutRepository.saveAllAndFlush(trackedWorkouts);
        for (int i = 0; i < 4; i++) {
            setTrackedWorkout(trackedWorkouts.get(i), i);
        }
    }

    private TrackedWorkout createTrackedForWorkout(int index) {
        if (index < 2) {
            return new TrackedWorkout(workout1, user1);
        } else {
            return new TrackedWorkout(workout2, user1);
        }
    }

    private void loadWorkouts() {
        ArrayList<Exercise> exercises = new ArrayList<>(List.of(exercise1, exercise2));
        ArrayList<Tag> tags = new ArrayList<>(List.of(tag1, tag2));

        Workout workout = new Workout(user1, "test", WorkoutGoal.MUSCLE_GAIN, tags, exercises);

        tags.remove(tag2);
        exercises.remove(exercise2);

        Workout workout0 = new Workout(user1, "testToo", WorkoutGoal.KEEP_WEIGHT, tags, exercises);

        List<Workout> workouts = new ArrayList<>(List.of(workout, workout0));
        workoutRepository.saveAllAndFlush(workouts);
        workout1 = workouts.get(0);
        workout2 = workouts.get(1);
    }
}