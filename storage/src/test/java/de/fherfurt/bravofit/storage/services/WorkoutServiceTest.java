package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.DataLoader;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.enums.WorkoutGoal;
import de.fherfurt.bravofit.storage.models.*;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.WorkoutFilterParams;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
@SpringBootTest
public class WorkoutServiceTest {
    @Autowired
    private WorkoutService workoutService;
    @Autowired
    private DataLoader dataLoader;
    private User user;
    private ExerciseModel exerciseModel1;
    private ExerciseModel exerciseModel2;
    private MetricsModel goalModel1;
    private MetricsModel goalModel2;
    private Workout workout;
    private TagModel tagModel1;
    private TagModel tagModel2;
    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    public void beforeEach() {
        dataLoader.clearAll();
        dataLoader.fillAll();
        user = dataLoader.getUser1();
        workout = dataLoader.getWorkout1();
    }

    @Test
    public void shouldGetAllWorkouts() {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                5,
                "created",
                SortOrder.ASC,
                DateFilter.PRE,
                0
        );
        WorkoutFilterParams workoutFilterParams = new WorkoutFilterParams(
                WorkoutGoal.ALL,
                "",
                ""
        );

        ResponseEntity<List<WorkoutModel>> workoutModels = workoutService.getAllWorkouts(defaultFilterParams, workoutFilterParams);

        assertEquals(HttpStatus.OK, workoutModels.getStatusCode());
        assertEquals(2, workoutModels.getBody().size());
    }

    @Test
    public void shouldGetAllWorkoutsWithFilter() {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                5,
                "created",
                SortOrder.ASC,
                DateFilter.PRE,
                0
        );
        WorkoutFilterParams workoutFilterParams = new WorkoutFilterParams(
                WorkoutGoal.MUSCLE_GAIN,
                "test",
                "e1"
        );

        ResponseEntity<List<WorkoutModel>> workoutModels = workoutService.getAllWorkouts(defaultFilterParams, workoutFilterParams);

        assertEquals(HttpStatus.OK, workoutModels.getStatusCode());
        assertEquals(1, workoutModels.getBody().size());
        assertEquals(workout.getId(), workoutModels.getBody().get(0).getId());
    }

    @Test
    public void shouldCreateWorkout() {
        tagModel1 = new TagModel(dataLoader.getTag1());
        tagModel2 = new TagModel(dataLoader.getTag2());
        exerciseModel1 = new ExerciseModel(dataLoader.getExercise1());
        exerciseModel2 = new ExerciseModel(dataLoader.getExercise2());
        goalModel1 = MetricsModelFactory.createMetricsModel(dataLoader.getGoal1());
        goalModel2 = MetricsModelFactory.createMetricsModel(dataLoader.getGoal2());
        List<TagModel> tagModels = new ArrayList<>();
        List<ExerciseModel> exerciseModels = new ArrayList<>();
        List<MetricsModel> goalModels = new ArrayList<>();
        tagModels.add(tagModel1);
        tagModels.add(tagModel2);
        exerciseModels.add(exerciseModel1);
        exerciseModels.add(exerciseModel2);
        goalModels.add(goalModel1);
        goalModels.add(goalModel2);

        WorkoutCreateModel newWorkout = new WorkoutCreateModel();
        newWorkout.setName("testCreate");
        newWorkout.setTags(tagModels);
        newWorkout.setExerciseInOrder(exerciseModels);
        newWorkout.setExerciseGoals(goalModels);

        ResponseEntity<WorkoutPageModel> result = workoutService.createWorkout(user.getEmail(), newWorkout);

        assertEquals(HttpStatus.ACCEPTED, result.getStatusCode());
        assertNotNull(result.getBody().getId());
        assertEquals(result.getBody().getName(), newWorkout.getName());
        assertEquals(2, result.getBody().getTags().size());
        assertEquals(2, result.getBody().getExerciseInOrder().size());
        assertEquals(2, result.getBody().getExerciseGoals().size());
    }

    @Test
    public void shouldNotCreateWorkoutDueInvalidTag() {
        tagModel1 = new TagModel(dataLoader.getTag1());
        long invalidTagId = dataLoader.getTagRepository().count() + 1;
        tagModel1.setId(invalidTagId);
        tagModel2 = new TagModel(dataLoader.getTag2());
        exerciseModel1 = new ExerciseModel(dataLoader.getExercise1());
        exerciseModel2 = new ExerciseModel(dataLoader.getExercise2());
        goalModel1 = MetricsModelFactory.createMetricsModel(dataLoader.getGoal1());
        goalModel2 = MetricsModelFactory.createMetricsModel(dataLoader.getGoal2());
        List<TagModel> tagModels = new ArrayList<>();
        List<ExerciseModel> exerciseModels = new ArrayList<>();
        List<MetricsModel> goalModels = new ArrayList<>();
        tagModels.add(tagModel1);
        tagModels.add(tagModel2);
        exerciseModels.add(exerciseModel1);
        exerciseModels.add(exerciseModel2);
        goalModels.add(goalModel1);
        goalModels.add(goalModel2);

        WorkoutCreateModel newWorkout = new WorkoutCreateModel();
        newWorkout.setName("testCreate");
        newWorkout.setTags(tagModels);
        newWorkout.setExerciseInOrder(exerciseModels);
        newWorkout.setExerciseGoals(goalModels);

        ResponseEntity<WorkoutPageModel> result = workoutService.createWorkout(user.getEmail(), newWorkout);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotCreateWorkoutDueInvalidExercise() {
        tagModel1 = new TagModel(dataLoader.getTag1());
        long invalidExerciseId = dataLoader.getExerciseRepository().count() + 1;
        tagModel2 = new TagModel(dataLoader.getTag2());
        exerciseModel1 = new ExerciseModel(dataLoader.getExercise1());
        exerciseModel1.setId(invalidExerciseId);
        exerciseModel2 = new ExerciseModel(dataLoader.getExercise2());
        goalModel1 = MetricsModelFactory.createMetricsModel(dataLoader.getGoal1());
        goalModel2 = MetricsModelFactory.createMetricsModel(dataLoader.getGoal2());
        List<TagModel> tagModels = new ArrayList<>();
        List<ExerciseModel> exerciseModels = new ArrayList<>();
        List<MetricsModel> goalModels = new ArrayList<>();
        tagModels.add(tagModel1);
        tagModels.add(tagModel2);
        exerciseModels.add(exerciseModel1);
        exerciseModels.add(exerciseModel2);
        goalModels.add(goalModel1);
        goalModels.add(goalModel2);

        WorkoutCreateModel newWorkout = new WorkoutCreateModel();
        newWorkout.setName("testCreate");
        newWorkout.setTags(tagModels);
        newWorkout.setExerciseInOrder(exerciseModels);
        newWorkout.setExerciseGoals(goalModels);

        ResponseEntity<WorkoutPageModel> result = workoutService.createWorkout(user.getEmail(), newWorkout);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotCreateWorkoutDueValidationFailed() {
        tagModel1 = new TagModel(dataLoader.getTag1());
        tagModel2 = new TagModel(dataLoader.getTag2());
        exerciseModel1 = new ExerciseModel(dataLoader.getExercise1());
        goalModel2 = MetricsModelFactory.createMetricsModel(dataLoader.getGoal2());
        List<TagModel> tagModels = new ArrayList<>();
        List<ExerciseModel> exerciseModels = new ArrayList<>();
        List<MetricsModel> goalModels = new ArrayList<>();
        tagModels.add(tagModel1);
        tagModels.add(tagModel2);
        exerciseModels.add(exerciseModel1);
        goalModels.add(goalModel2);

        WorkoutCreateModel newWorkout = new WorkoutCreateModel();
        newWorkout.setName("testCreate");
        newWorkout.setTags(tagModels);
        newWorkout.setExerciseInOrder(exerciseModels);
        newWorkout.setExerciseGoals(goalModels);

        ResponseEntity<WorkoutPageModel> result = workoutService.createWorkout(user.getEmail(), newWorkout);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldUpdateWorkout() {
        entityManager.detach(workout);
        ResponseEntity<WorkoutPageModel> workoutModelToUpdate = workoutService.getWorkout(workout.getId(), user.getEmail());
        workoutModelToUpdate.getBody().setName("testUpdated");
        TagModel removedTagModel = workoutModelToUpdate.getBody().getTags().get(0);
        ExerciseModel removedExerciseModel = workoutModelToUpdate.getBody().getExerciseInOrder().get(1);
        MetricsModel removedGoalModel = workoutModelToUpdate.getBody().getExerciseGoals().get(1);
        workoutModelToUpdate.getBody().getTags().remove(removedTagModel);
        workoutModelToUpdate.getBody().getExerciseInOrder().remove(removedExerciseModel);
        workoutModelToUpdate.getBody().getExerciseGoals().remove(removedGoalModel);

        ResponseEntity<WorkoutPageModel> updatedWorkoutModel = workoutService.updateWorkout(workout.getId(), user.getEmail(), workoutModelToUpdate.getBody());

        assertEquals(HttpStatus.OK, updatedWorkoutModel.getStatusCode());
        assertEquals(workoutModelToUpdate.getBody().getName(), updatedWorkoutModel.getBody().getName());
        assertEquals(workoutModelToUpdate.getBody().getTags().get(0).getId(), updatedWorkoutModel.getBody().getTags().get(0).getId());
        assertEquals(1, workoutModelToUpdate.getBody().getTags().size());
        assertFalse(workoutModelToUpdate.getBody().getTags().contains(removedTagModel));
        assertEquals(1, workoutModelToUpdate.getBody().getExerciseInOrder().size());
        assertFalse(workoutModelToUpdate.getBody().getExerciseInOrder().contains(removedExerciseModel));
        assertEquals(1, workoutModelToUpdate.getBody().getExerciseGoals().size());
        assertFalse(workoutModelToUpdate.getBody().getExerciseGoals().contains(removedGoalModel));
    }

    @Test
    public void shouldNotUpdateWorkoutDueInvalidId() {
        ResponseEntity<WorkoutPageModel> workoutModelToUpdate = workoutService.getWorkout(workout.getId(), user.getEmail());
        workoutModelToUpdate.getBody().setName("testUpdated");
        TagModel removedTagModel = workoutModelToUpdate.getBody().getTags().get(0);
        workoutModelToUpdate.getBody().getTags().remove(removedTagModel);

        ResponseEntity<WorkoutPageModel> result = workoutService.updateWorkout(-1L, user.getEmail(), workoutModelToUpdate.getBody());

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateWorkoutDueInvalidTag() {
        ResponseEntity<WorkoutPageModel> workoutModelToUpdate = workoutService.getWorkout(workout.getId(), user.getEmail());
        long invalidTagId = dataLoader.getTagRepository().count() + 1;
        workoutModelToUpdate.getBody().getTags().get(0).setId(invalidTagId);
        long workoutId = workoutModelToUpdate.getBody().getId();

        ResponseEntity<WorkoutPageModel> result = workoutService.updateWorkout(workoutId, user.getEmail(), workoutModelToUpdate.getBody());

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateWorkoutDueInvalidExercise() {
        ResponseEntity<WorkoutPageModel> workoutModelToUpdate = workoutService.getWorkout(workout.getId(), user.getEmail());
        long invalidExerciseId = dataLoader.getExerciseRepository().count() + 1;
        workoutModelToUpdate.getBody().getExerciseInOrder().get(0).setId(invalidExerciseId);
        long workoutId = workoutModelToUpdate.getBody().getId();

        ResponseEntity<WorkoutPageModel> result = workoutService.updateWorkout(workoutId, user.getEmail(), workoutModelToUpdate.getBody());

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateWorkoutDueInvalidGoals() {
        entityManager.detach(workout);
        ResponseEntity<WorkoutPageModel> workoutModelToUpdate = workoutService.getWorkout(workout.getId(), user.getEmail());
        workoutModelToUpdate.getBody().setName("testUpdated");
        TagModel removedTagModel = workoutModelToUpdate.getBody().getTags().get(0);
        workoutModelToUpdate.getBody().getTags().remove(removedTagModel);
        workoutModelToUpdate.getBody().getExerciseGoals().remove(0);

        ResponseEntity<WorkoutPageModel> result = workoutService.updateWorkout(workout.getId(), user.getEmail(), workoutModelToUpdate.getBody());

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    void shouldDeleteWorkout() {
        ResponseEntity<WorkoutPageModel> workoutModelToDelete = workoutService.getWorkout(workout.getId(), user.getEmail());
        assertEquals(HttpStatus.OK, workoutModelToDelete.getStatusCode());

        entityManager.detach(workout);
        ResponseEntity result = workoutService.deleteWorkout(workout.getId(), user.getEmail());

        assertEquals(HttpStatus.OK, result.getStatusCode());
        ResponseEntity<WorkoutPageModel> deletedWorkoutModel = workoutService.getWorkout(workout.getId(), user.getEmail());
        assertEquals(HttpStatus.BAD_REQUEST, deletedWorkoutModel.getStatusCode());
    }

    @Test
    public void shouldNotDeleteWorkoutDueInvalidId() {
        ResponseEntity result = workoutService.deleteWorkout(-1L, user.getEmail());
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }
}
