package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.DataLoader;
import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseDifficulty;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseExecution;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.Muscle;
import de.fherfurt.bravofit.storage.models.ExerciseCreateModel;
import de.fherfurt.bravofit.storage.models.ExerciseModel;
import de.fherfurt.bravofit.storage.models.TagModel;
import de.fherfurt.bravofit.storage.repositories.TagRepository;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.ExerciseFilterParams;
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
public class ExerciseServiceTest {
    @Autowired
    private ExerciseService exerciseService;
    @Autowired
    private DataLoader dataLoader;
    @Autowired
    private TagRepository tagRepository;
    private User user;
    private Exercise exercise;
    private TagModel tagModel1;
    private TagModel tagModel2;
    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    public void beforeEach() {
        dataLoader.clearAll();
        dataLoader.fillAll();
        user = dataLoader.getUser1();
        exercise = dataLoader.getExercise1();
    }

    @Test
    public void shouldGetAllExercises() {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                5,
                "created",
                SortOrder.ASC,
                DateFilter.PRE,
                0
        );
        ExerciseFilterParams exerciseFilterParams = new ExerciseFilterParams(
                ExerciseDifficulty.ALL,
                ExerciseExecution.ALL,
                ExerciseType.NO_FILTER,
                Muscle.ALL,
                ""
        );

        ResponseEntity<List<ExerciseModel>> exerciseModels = exerciseService.getAllExercises(defaultFilterParams, exerciseFilterParams);

        assertEquals(HttpStatus.OK, exerciseModels.getStatusCode());
        assertEquals(2, exerciseModels.getBody().size());
    }

    @Test
    public void shouldGetAllExercisesWithFilter() {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                5,
                "created",
                SortOrder.ASC,
                DateFilter.PRE,
                0
        );
        ExerciseFilterParams exerciseFilterParams = new ExerciseFilterParams(
                ExerciseDifficulty.BEGINNER,
                ExerciseExecution.BAND,
                ExerciseType.ENDURANCE,
                Muscle.BICEPS,
                "test"
        );

        ResponseEntity<List<ExerciseModel>> exerciseModels = exerciseService.getAllExercises(defaultFilterParams, exerciseFilterParams);

        assertEquals(HttpStatus.OK, exerciseModels.getStatusCode());
        assertEquals(1, exerciseModels.getBody().size());
        assertEquals(exercise.getId(), exerciseModels.getBody().get(0).getId());
    }

    @Test
    public void shouldCreateExercise() {
        tagModel1 = new TagModel(dataLoader.getTag1());
        tagModel2 = new TagModel(dataLoader.getTag2());
        List<TagModel> tagModels = new ArrayList<>();
        tagModels.add(tagModel1);
        tagModels.add(tagModel2);
        ExerciseCreateModel newExercise = new ExerciseCreateModel();
        newExercise.setName("testCreate");
        newExercise.setTags(tagModels);
        ExerciseType exerciseType = ExerciseType.ENDURANCE;
        newExercise.setType(exerciseType);

        ResponseEntity<ExerciseModel> result = exerciseService.createExercise(user.getEmail(), newExercise);

        assertEquals(HttpStatus.ACCEPTED, result.getStatusCode());
        assertNotNull(result.getBody().getId());
        assertEquals(result.getBody().getName(), newExercise.getName());
        assertEquals(2, result.getBody().getTags().size());
        assertEquals(exerciseType, result.getBody().getType());
    }

    @Test
    public void shouldNotCreateExerciseDueInvalidTag() {
        tagModel1 = new TagModel(dataLoader.getTag1());
        tagModel2 = new TagModel(dataLoader.getTag2());
        tagModel1.setId(tagRepository.count() + 1);
        List<TagModel> tagModels = new ArrayList<>();
        tagModels.add(tagModel1);
        tagModels.add(tagModel2);
        ExerciseCreateModel newExercise = new ExerciseCreateModel();
        newExercise.setName("testCreate");
        newExercise.setTags(tagModels);

        ResponseEntity<ExerciseModel> result = exerciseService.createExercise(user.getEmail(), newExercise);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldUpdateExercise() {
        ResponseEntity<ExerciseModel> exerciseModelToUpdate = exerciseService.getExercise(exercise.getId(), user.getEmail());
        exerciseModelToUpdate.getBody().setName("testUpdated");
        exerciseModelToUpdate.getBody().setDescription("updated description");
        TagModel removedTagModel = exerciseModelToUpdate.getBody().getTags().get(0);
        exerciseModelToUpdate.getBody().getTags().remove(removedTagModel);

        ResponseEntity<ExerciseModel> updatedExerciseModel = exerciseService.updateExercise(exercise.getId(), user.getEmail(), exerciseModelToUpdate.getBody());

        assertEquals(HttpStatus.OK, updatedExerciseModel.getStatusCode());
        assertEquals(exerciseModelToUpdate.getBody().getName(), updatedExerciseModel.getBody().getName());
        assertEquals(exerciseModelToUpdate.getBody().getDescription(), updatedExerciseModel.getBody().getDescription());
        assertEquals(exerciseModelToUpdate.getBody().getTags().get(0).getId(), updatedExerciseModel.getBody().getTags().get(0).getId());
        assertEquals(1, updatedExerciseModel.getBody().getTags().size());
        assertFalse(updatedExerciseModel.getBody().getTags().contains(removedTagModel));

    }

    @Test
    public void shouldNotUpdateExerciseDueInvalidId() {
        ResponseEntity<ExerciseModel> exerciseModelToUpdate = exerciseService.getExercise(exercise.getId(), user.getEmail());
        exerciseModelToUpdate.getBody().setName("testUpdated");
        exerciseModelToUpdate.getBody().setDescription("updated description");
        TagModel removedTagModel = exerciseModelToUpdate.getBody().getTags().get(0);
        exerciseModelToUpdate.getBody().getTags().remove(removedTagModel);

        ResponseEntity<ExerciseModel> result = exerciseService.updateExercise(-1L, user.getEmail(), exerciseModelToUpdate.getBody());

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateExerciseDueInvalidTag() {
        ResponseEntity<ExerciseModel> exerciseModelToUpdate = exerciseService.getExercise(exercise.getId(), user.getEmail());
        long invalidTagId = tagRepository.count() + 1;
        exerciseModelToUpdate.getBody().getTags().get(0).setId(invalidTagId);
        long exerciseId = exerciseModelToUpdate.getBody().getId();

        ResponseEntity<ExerciseModel> result = exerciseService.updateExercise(exerciseId, user.getEmail(), exerciseModelToUpdate.getBody());

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    void shouldDeleteExercise() {
        Workout workout1 = dataLoader.getWorkout1();
        Workout workout2 = dataLoader.getWorkout2();
        ResponseEntity<ExerciseModel> exerciseModelToDelete = exerciseService.getExercise(exercise.getId(), user.getEmail());
        assertEquals(HttpStatus.OK, exerciseModelToDelete.getStatusCode());

        entityManager.detach(exercise);
        entityManager.detach(workout1);
        entityManager.detach(workout2);
        ResponseEntity result = exerciseService.deleteExercise(exercise.getId(), user.getEmail());

        assertEquals(HttpStatus.OK, result.getStatusCode());
        ResponseEntity<ExerciseModel> deletedExerciseModel = exerciseService.getExercise(exercise.getId(), user.getEmail());
        assertEquals(HttpStatus.BAD_REQUEST, deletedExerciseModel.getStatusCode());
    }

    @Test
    public void shouldNotDeleteExerciseDueInvalidId() {
        ResponseEntity result = exerciseService.deleteExercise(-1L, user.getEmail());
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }
}
