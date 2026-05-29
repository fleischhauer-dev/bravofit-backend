package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.entities.*;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.ExerciseModel;
import de.fherfurt.bravofit.storage.models.WorkoutCreateModel;
import de.fherfurt.bravofit.storage.models.WorkoutModel;
import de.fherfurt.bravofit.storage.models.WorkoutPageModel;
import de.fherfurt.bravofit.storage.models.metrics.EnduranceMetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.RepetitionMetricsModel;
import de.fherfurt.bravofit.storage.repositories.*;
import de.fherfurt.bravofit.storage.services.helper.MetricsServiceHelper;
import de.fherfurt.bravofit.storage.services.helper.PaginationHelper;
import de.fherfurt.bravofit.storage.services.helper.TagServiceHelper;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.WorkoutFilterParams;
import de.fherfurt.bravofit.storage.services.helper.specifications.DefaultSpecifications;
import de.fherfurt.bravofit.storage.services.helper.specifications.WorkoutSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing and interacting with workout data.
 *
 * @author @ni8624sc
 */
@Service
public class WorkoutService {
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final MetricsRepository metricsRepository;
    private final TrackedWorkoutRepository trackedWorkoutRepository;
    private final TrackedWorkoutService trackedWorkoutService;
    private final TagServiceHelper tagServiceHelper;
    private final MetricsServiceHelper metricsServiceHelper;

    public WorkoutService(ExerciseRepository exerciseRepository, UserRepository userRepository, WorkoutRepository workoutRepository, MetricsRepository metricsRepository, TrackedWorkoutRepository trackedWorkoutRepository, TrackedWorkoutService trackedWorkoutService, TagServiceHelper tagServiceHelper, MetricsServiceHelper metricsServiceHelper) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.metricsRepository = metricsRepository;
        this.trackedWorkoutRepository = trackedWorkoutRepository;
        this.trackedWorkoutService = trackedWorkoutService;
        this.tagServiceHelper = tagServiceHelper;
        this.metricsServiceHelper = metricsServiceHelper;
    }

    /**
     * Retrieves a list of workouts based on the provided filters and paging parameters.
     *
     * @param defaultFilterParams Parameters for filtering and paging.
     * @param workoutFilterParams Additional parameters for workout filtering.
     * @return A ResponseEntity containing a list of WorkoutModels with status code ok.
     */
    public ResponseEntity<List<WorkoutModel>> getAllWorkouts(DefaultFilterParams defaultFilterParams, WorkoutFilterParams workoutFilterParams) {
        Pageable pageable = PaginationHelper.createPageable(
                defaultFilterParams.getPageNumber(),
                defaultFilterParams.getPageSize(),
                defaultFilterParams.getSortBy(),
                defaultFilterParams.getSortOder());
        Specification<Workout> filter = Specification
                .where(WorkoutSpecifications.withGoal(workoutFilterParams.getGoal()))
                .and(DefaultSpecifications.withDateFilter(defaultFilterParams.getDateFilter(), defaultFilterParams.getDate()))
                .and(DefaultSpecifications.withCreatedByEmail(defaultFilterParams.getEmail()))
                .and(DefaultSpecifications.withTag(workoutFilterParams.getTagName()))
                .and(WorkoutSpecifications.withExercise(workoutFilterParams.getExerciseName()));
        Page<Workout> workoutListFromDb = workoutRepository.findAll(filter, pageable);
        ArrayList<WorkoutModel> workoutModels = new ArrayList<>();

        if (!workoutListFromDb.isEmpty()) {
            for (Workout workout : workoutListFromDb) {
                workoutModels.add(new WorkoutModel(workout));
            }
        }
        return ResponseEntity
                .ok()
                .body(workoutModels);
    }

    /**
     * Retrieves a single workout by its ID and the associated user's email.
     *
     * @param id    The ID of the workout.
     * @param email The email of the user.
     * @return A ResponseEntity containing the requested WorkoutPageModel with status code ok if the workout exists, otherwise status code bad request.
     */
    public ResponseEntity<WorkoutPageModel> getWorkout(Long id, String email) {
        User user = userRepository.findByEmail(email);
        Workout workoutFromDB = workoutRepository.findByIdAndCreatedBy(id, user);

        if (workoutFromDB == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        WorkoutPageModel workoutPageModel = new WorkoutPageModel(workoutFromDB);
        return ResponseEntity
                .ok()
                .body(workoutPageModel);
    }

    /**
     * Creates a new workout for the specified user.
     *
     * @param email              The email of the user creating the workout.
     * @param workoutCreateModel The workout data for creation.
     * @return A ResponseEntity containing the newly created WorkoutPageModel with status code ok or bad req in error case
     */
    public ResponseEntity<WorkoutPageModel> createWorkout(String email, WorkoutCreateModel workoutCreateModel) {
        User user = userRepository.findByEmail(email);
        List<Tag> tags = tagServiceHelper.createTagListFromModel(user, workoutCreateModel.getTags());
        if (tags == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        List<Exercise> exercises = createExerciseListFromModel(user, workoutCreateModel.getExerciseInOrder());
        if (exercises == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        Workout newWorkout = createWorkoutFromCreateModel(user, workoutCreateModel, tags, exercises);
        workoutRepository.saveAndFlush(newWorkout);
        List<Metrics> goals = createMetrics(newWorkout, workoutCreateModel.getExerciseGoals(), user);
        if (goals == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        newWorkout.getExerciseGoals().addAll(goals);
        workoutRepository.saveAndFlush(newWorkout);
        return ResponseEntity
                .accepted()
                .body(new WorkoutPageModel(newWorkout));
    }

    /**
     * Updates an existing workout for the specified user.
     *
     * @param id                       The ID of the workout to update.
     * @param email                    The email of the user updating the workout.
     * @param workoutPageModelToUpdate The updated workout data.
     * @return A ResponseEntity containing the updated WorkoutPageModel with status code ok if the workout exists, otherwise status code bad request.
     */
    public ResponseEntity<WorkoutPageModel> updateWorkout(Long id, String email, WorkoutPageModel workoutPageModelToUpdate) {
        User user = userRepository.findByEmail(email);
        Workout workoutFromDb = workoutRepository.findByIdAndCreatedBy(id, user);
        if (workoutFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        List<Tag> tags = tagServiceHelper.createTagListFromModel(user, workoutPageModelToUpdate.getTags());
        if (tags == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        List<Exercise> exercises = createExerciseListFromModel(user, workoutPageModelToUpdate.getExerciseInOrder());
        if (exercises == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        List<Metrics> exerciseGoals = workoutFromDb.getExerciseGoals();
        for (Metrics exerciseGoal : exerciseGoals) {
            if (exerciseGoal != null) {
                metricsRepository.delete(exerciseGoal);
            }
        }
        Workout workout = createWorkoutFromModel(workoutPageModelToUpdate, workoutFromDb, tags, exercises);
        List<Metrics> goals = createMetrics(workout, workoutPageModelToUpdate.getExerciseGoals(), user);
        if (goals == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        workout.getExerciseGoals().addAll(goals);
        Workout updatedWorkout = workoutRepository.saveAndFlush(workout);
        return ResponseEntity
                .ok()
                .body(new WorkoutPageModel(updatedWorkout));
    }

    /**
     * Deletes a workout owned by the specified user.
     *
     * @param id    The ID of the workout to delete.
     * @param email The email of the user deleting the workout.
     * @return A ResponseEntity with status code ok if the workout exists, otherwise status code bad request.
     */
    public ResponseEntity deleteWorkout(Long id, String email) {
        User user = userRepository.findByEmail(email);
        Workout workoutFromDb = workoutRepository.findByIdAndCreatedBy(id, user);
        if (workoutFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        List<Metrics> exerciseGoals = workoutFromDb.getExerciseGoals();
        for (Metrics exerciseGoal : exerciseGoals) {
            if (exerciseGoal != null) {
                metricsRepository.delete(exerciseGoal);
            }
        }
        List<TrackedWorkout> removedTrackedWorkouts = trackedWorkoutRepository.findAllByCreatedByAndWorkout(user, workoutFromDb);
        for (TrackedWorkout trackedWorkout : removedTrackedWorkouts) {
            trackedWorkoutService.deleteTrackedWorkout(trackedWorkout.getId(), user.getEmail());
        }

        workoutRepository.delete(workoutFromDb);
        return ResponseEntity
                .ok()
                .build();
    }

    /**
     * Creates a list of Exercise objects from the provided ExerciseModel list, filtering by the user.
     *
     * @param user           The user associated with the exercises.
     * @param exerciseModels The list of ExerciseModel objects to create exercises from.
     * @return A list of Exercise objects, or null if invalid
     */
    private List<Exercise> createExerciseListFromModel(User user, List<ExerciseModel> exerciseModels) {
        List<Exercise> exercises = new ArrayList<>();
        for (ExerciseModel exerciseModel : exerciseModels) {
            Exercise exerciseFromDb = exerciseRepository.findByIdAndCreatedBy(exerciseModel.getId(), user);
            if (exerciseFromDb != null) {
                exercises.add(exerciseFromDb);
            } else {
                return null;
            }
        }
        return exercises;
    }

    /**
     * Creates new Metrics for a Workout based on the provided MetricsModel list and associates them with exercises.
     *
     * @param workout       The workout for which to create metrics.
     * @param metricsModels The list of MetricsModel objects representing exercise goals.
     * @param user          The user associated with the metrics.
     * @return list of Metrics created for the workout.
     * If validation fails (e.g., metrics type doesn't match exercise type), null is returned.
     */
    private List<Metrics> createMetrics(Workout workout, List<MetricsModel> metricsModels, User user) {
        List<MetricsModel> metricsModelsToCreate = new ArrayList<>();
        for (int i = 0; i < workout.getExerciseInOrder().size(); i++) {
            Exercise exercise = workout.getExerciseInOrder().get(i);
            if (metricsModels.size() > i) {
                MetricsModel metricsModel = metricsModels.get(i);
                if (!((metricsModel instanceof EnduranceMetricsModel && exercise.getType() == ExerciseType.ENDURANCE)
                        || (metricsModel instanceof RepetitionMetricsModel && exercise.getType() == ExerciseType.REPETITION))) {
                    return null;
                }
                Metrics newMetrics = MetricsFactory.createNewMetricsForWorkout(exercise, workout, user);
                metricsRepository.saveAndFlush(newMetrics);
                metricsModel.setId(newMetrics.getId());
                metricsModelsToCreate.add(metricsModel);
            }
        }
        return metricsServiceHelper.updateMetricsList(metricsModelsToCreate);
    }

    /**
     * Creates a new Workout instance from the provided WorkoutPageModel, existing Workout, and associated data.
     *
     * @param workoutPageModelToUpdate The updated workout data.
     * @param workoutFromDb            The existing workout being updated.
     * @param workoutTagsFromDb        The list of tags associated with the workout.
     * @param workoutExercisesFromDb   The list of exercises associated with the workout.
     * @return An updated Workout instance.
     */
    private Workout createWorkoutFromModel(WorkoutPageModel workoutPageModelToUpdate, Workout workoutFromDb, List<Tag> workoutTagsFromDb, List<Exercise> workoutExercisesFromDb) {
        return new Workout(
                workoutFromDb.getId(),
                workoutFromDb.getCreated(),
                workoutFromDb.getUpdated(),
                workoutFromDb.getCreatedBy(),
                workoutPageModelToUpdate.getName(),
                workoutPageModelToUpdate.getGoal(),
                new ArrayList<>(),
                workoutTagsFromDb,
                workoutExercisesFromDb,
                new ArrayList<>()
        );
    }

    /**
     * Creates a new Workout instance from the provided WorkoutCreateModel and associated data.
     *
     * @param user                   The user creating the workout.
     * @param workoutCreateModel     The workout data for creation.
     * @param workoutTagsFromDb      The list of tags associated with the workout.
     * @param workoutExercisesFromDb The list of exercises associated with the workout.
     * @return A new Workout instance.
     */
    private Workout createWorkoutFromCreateModel(User user, WorkoutCreateModel workoutCreateModel, List<Tag> workoutTagsFromDb, List<Exercise> workoutExercisesFromDb) {
        return new Workout(user,
                workoutCreateModel.getName(),
                workoutCreateModel.getGoal(),
                workoutTagsFromDb,
                workoutExercisesFromDb
        );
    }
}

