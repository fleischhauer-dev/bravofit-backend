package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.Tag;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.models.ExerciseCreateModel;
import de.fherfurt.bravofit.storage.models.ExerciseModel;
import de.fherfurt.bravofit.storage.repositories.ExerciseRepository;
import de.fherfurt.bravofit.storage.repositories.MetricsRepository;
import de.fherfurt.bravofit.storage.repositories.UserRepository;
import de.fherfurt.bravofit.storage.repositories.WorkoutRepository;
import de.fherfurt.bravofit.storage.services.helper.PaginationHelper;
import de.fherfurt.bravofit.storage.services.helper.TagServiceHelper;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.ExerciseFilterParams;
import de.fherfurt.bravofit.storage.services.helper.specifications.DefaultSpecifications;
import de.fherfurt.bravofit.storage.services.helper.specifications.ExerciseSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing and interacting with exercise data.
 *
 * @author @ni8624sc
 */
@Service
public class ExerciseService {
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final MetricsRepository metricsRepository;
    private final TagServiceHelper tagServiceHelper;

    public ExerciseService(ExerciseRepository exerciseRepository, UserRepository userRepository, WorkoutRepository workoutRepository, MetricsRepository metricsRepository, TagServiceHelper tagServiceHelper) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.metricsRepository = metricsRepository;
        this.tagServiceHelper = tagServiceHelper;
    }

    /**
     * Retrieves a list of exercises based on the provided filters and paging parameters.
     *
     * @param defaultFilterParams  Parameters for filtering and paging.
     * @param exerciseFilterParams Additional parameters for exercise filtering.
     * @return A ResponseEntity containing a list of ExerciseModels with status code ok.
     */
    public ResponseEntity<List<ExerciseModel>> getAllExercises(DefaultFilterParams defaultFilterParams, ExerciseFilterParams exerciseFilterParams) {
        Pageable pageable = PaginationHelper.createPageable(
                defaultFilterParams.getPageNumber(),
                defaultFilterParams.getPageSize(),
                defaultFilterParams.getSortBy(),
                defaultFilterParams.getSortOder());
        Specification<Exercise> filter = Specification
                .where(ExerciseSpecifications.withDifficulty(exerciseFilterParams.getDifficulty()))
                .and(DefaultSpecifications.withDateFilter(defaultFilterParams.getDateFilter(), defaultFilterParams.getDate()))
                .and(DefaultSpecifications.withCreatedByEmail(defaultFilterParams.getEmail()))
                .and(ExerciseSpecifications.withExerciseExecution(exerciseFilterParams.getExerciseExecution()))
                .and(ExerciseSpecifications.withType(exerciseFilterParams.getType()))
                .and(ExerciseSpecifications.withMuscle(exerciseFilterParams.getMuscle()))
                .and(DefaultSpecifications.withTag(exerciseFilterParams.getTagName()));
        Page<Exercise> exerciseListFromDb = exerciseRepository.findAll(filter, pageable);
        ArrayList<ExerciseModel> exerciseModels = new ArrayList<>();

        if (!exerciseListFromDb.isEmpty()) {
            for (Exercise exercise : exerciseListFromDb) {
                exerciseModels.add(new ExerciseModel(exercise));
            }
        }
        return ResponseEntity
                .ok()
                .body(exerciseModels);
    }

    /**
     * Retrieves a single exercise by its ID and the associated user's email.
     *
     * @param id    The ID of the exercise.
     * @param email The email of the user.
     * @return A ResponseEntity containing the requested ExerciseModel with status code ok if the exercise exists, otherwise status code bad request.
     */
    public ResponseEntity<ExerciseModel> getExercise(Long id, String email) {
        User user = userRepository.findByEmail(email);
        Exercise exerciseFromDB = exerciseRepository.findByIdAndCreatedBy(id, user);

        if (exerciseFromDB == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        ExerciseModel exerciseModel = new ExerciseModel(exerciseFromDB);
        return ResponseEntity
                .ok()
                .body(exerciseModel);
    }

    /**
     * Creates a new exercise for the specified user.
     *
     * @param email               The email of the user creating the exercise.
     * @param exerciseCreateModel The exercise data for creation.
     * @return A ResponseEntity containing the newly created ExerciseModel with status code ok or bad req in error case
     */
    public ResponseEntity<ExerciseModel> createExercise(String email, ExerciseCreateModel exerciseCreateModel) {
        User user = userRepository.findByEmail(email);
        List<Tag> tags = tagServiceHelper.createTagListFromModel(user, exerciseCreateModel.getTags());
        if (tags == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        Exercise newExercise = createExerciseFromCreateModel(user, exerciseCreateModel, tags);
        exerciseRepository.saveAndFlush(newExercise);
        return ResponseEntity
                .accepted()
                .body(new ExerciseModel(newExercise));
    }

    /**
     * Updates an existing exercise for the specified user.
     *
     * @param id                    The ID of the exercise to update.
     * @param email                 The email of the user updating the exercise.
     * @param exerciseModelToUpdate The updated exercise data.
     * @return A ResponseEntity containing the updated ExerciseModel with status code ok if the exercise exists, otherwise status code bad request.
     */
    public ResponseEntity<ExerciseModel> updateExercise(Long id, String email, ExerciseModel exerciseModelToUpdate) {
        User user = userRepository.findByEmail(email);
        Exercise exerciseFromDb = exerciseRepository.findByIdAndCreatedBy(id, user);
        if (exerciseFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        List<Tag> tags = tagServiceHelper.createTagListFromModel(user, exerciseModelToUpdate.getTags());
        if (tags == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        Exercise exercise = createExerciseFromModel(exerciseModelToUpdate, exerciseFromDb, tags);
        Exercise updatedExercise = exerciseRepository.saveAndFlush(exercise);
        return ResponseEntity
                .ok()
                .body(new ExerciseModel(updatedExercise));
    }

    /**
     * Deletes an exercise owned by the specified user.
     *
     * @param id    The ID of the exercise to delete.
     * @param email The email of the user deleting the exercise.
     * @return A ResponseEntity with status code ok if the exercise exists, otherwise status code bad request.
     */
    public ResponseEntity deleteExercise(Long id, String email) {
        User user = userRepository.findByEmail(email);
        Exercise exerciseFromDb = exerciseRepository.findByIdAndCreatedBy(id, user);
        if (exerciseFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        metricsRepository.deleteAll(exerciseFromDb.getMetricsList());
        List<Workout> workouts = workoutRepository.findAllByCreatedByAndExerciseInOrderContaining(user, exerciseFromDb);
        for (Workout workout : workouts) {
            workout.getExerciseInOrder().remove(exerciseFromDb);
        }
        workoutRepository.saveAllAndFlush(workouts);
        exerciseRepository.delete(exerciseFromDb);
        return ResponseEntity
                .ok()
                .build();
    }

    /**
     * Creates a new Exercise instance from the provided ExerciseCreateModel and associated data.
     *
     * @param user                The user creating the exercise.
     * @param exerciseCreateModel The exercise data for creation.
     * @param exerciseTagsFromDb  The list of tags associated with the exercise.
     * @return A new Exercise instance.
     */
    private Exercise createExerciseFromCreateModel(User user, ExerciseCreateModel exerciseCreateModel, List<Tag> exerciseTagsFromDb) {
        return new Exercise(user,
                exerciseCreateModel.getName(),
                exerciseCreateModel.getDescription(),
                exerciseCreateModel.getSteps(),
                exerciseCreateModel.getDifficulty(),
                exerciseCreateModel.getExerciseExecution(),
                exerciseCreateModel.getType(),
                exerciseCreateModel.getMuscles(),
                exerciseTagsFromDb);
    }

    /**
     * Creates an updated Exercise instance from the provided ExerciseModel, existing Exercise, and associated data.
     *
     * @param exerciseModelToUpdate The updated exercise data.
     * @param exerciseFromDb        The existing exercise being updated.
     * @param exerciseTagsFromDb    The list of tags associated with the exercise.
     * @return An updated Exercise instance.
     */
    private Exercise createExerciseFromModel(ExerciseModel exerciseModelToUpdate, Exercise exerciseFromDb, List<Tag> exerciseTagsFromDb) {
        return new Exercise(
                exerciseFromDb.getId(),
                exerciseFromDb.getCreated(),
                exerciseFromDb.getUpdated(),
                exerciseFromDb.getCreatedBy(),
                exerciseModelToUpdate.getName(),
                exerciseModelToUpdate.getDescription(),
                exerciseModelToUpdate.getSteps(),
                exerciseModelToUpdate.getDifficulty(),
                exerciseModelToUpdate.getExerciseExecution(),
                exerciseModelToUpdate.getType(),
                exerciseModelToUpdate.getMuscles(),
                exerciseTagsFromDb,
                exerciseFromDb.getMetricsList(),
                exerciseFromDb.getWorkoutList()
        );
    }
}
