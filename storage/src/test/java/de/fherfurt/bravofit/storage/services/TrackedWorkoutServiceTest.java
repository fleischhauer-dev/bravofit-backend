package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.DataLoader;
import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.metrics.EnduranceMetrics;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.entities.metrics.RepetitionMetrics;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutModel;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutPageModel;
import de.fherfurt.bravofit.storage.models.metrics.EnduranceMetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.RepetitionMetricsModel;
import de.fherfurt.bravofit.storage.repositories.MetricsRepository;
import de.fherfurt.bravofit.storage.repositories.TrackedWorkoutRepository;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TrackedWorkoutServiceTest {
    @Autowired
    private TrackedWorkoutService trackedWorkoutService;
    @Autowired
    private DataLoader dataLoader;
    @Autowired
    private MetricsRepository metricsRepository;
    @Autowired
    private TrackedWorkoutRepository trackedWorkoutRepository;
    @PersistenceContext
    private EntityManager entityManager;
    private User user;
    private TrackedWorkout trackedWorkout;

    @BeforeEach
    public void beforeEach() {
        dataLoader.clearAll();
        dataLoader.fillAll();
        user = dataLoader.getUser1();
        trackedWorkout = dataLoader.getTrackedWorkout1();
        entityManager.detach(trackedWorkout);
    }

    @Test
    public void shouldGetAllTrackedWorkoutsPage2() {
        int pageSize = 2;
        long workoutId = 0;
        String sortBy = "id";
        SortOrder sortOrder = SortOrder.DESC;
        DateFilter dateFilter = DateFilter.POST;
        long date = 0;
        String userMail = user.getEmail();
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                userMail,
                0,
                pageSize,
                sortBy,
                sortOrder,
                dateFilter,
                date
        );
        DefaultFilterParams defaultFilterParams1 = new DefaultFilterParams(
                userMail,
                1,
                pageSize,
                sortBy,
                sortOrder,
                dateFilter,
                date
        );

        ResponseEntity<List<TrackedWorkoutModel>> result = trackedWorkoutService.getAllTrackedWorkouts(workoutId, defaultFilterParams);
        ResponseEntity<List<TrackedWorkoutModel>> resultPage2 = trackedWorkoutService.getAllTrackedWorkouts(workoutId, defaultFilterParams1);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(HttpStatus.OK, resultPage2.getStatusCode());
        assertFalse(result.getBody().isEmpty());
        assertFalse(resultPage2.getBody().isEmpty());
        assertEquals(pageSize, result.getBody().size());
        assertEquals(pageSize, resultPage2.getBody().size());

        long trackedModelId = result.getBody().get(0).getId();
        long trackedModelId1 = result.getBody().get(1).getId();
        long trackedModelId2 = resultPage2.getBody().get(0).getId();
        long trackedModelId3 = resultPage2.getBody().get(1).getId();

        assertTrue(trackedModelId > trackedModelId1 && trackedModelId1 > trackedModelId2 && trackedModelId2 > trackedModelId3);

    }

    @Test
    public void shouldGetAllTrackedWorkoutsWithWorkoutId() {
        int pageSize = 2;
        long workoutId = dataLoader.getWorkout1().getId();
        String sortBy = "id";
        SortOrder sortOrder = SortOrder.ASC;
        DateFilter dateFilter = DateFilter.POST;
        long date = 0;
        String userMail = user.getEmail();
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                userMail,
                0,
                pageSize,
                sortBy,
                sortOrder,
                dateFilter,
                date
        );

        ResponseEntity<List<TrackedWorkoutModel>> result = trackedWorkoutService.getAllTrackedWorkouts(workoutId, defaultFilterParams);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(result.getBody().isEmpty());
        assertEquals(pageSize, result.getBody().size());

        TrackedWorkoutModel trackedModel = result.getBody().get(0);
        TrackedWorkoutModel trackedModel1 = result.getBody().get(1);

        assertTrue(trackedModel.getId() < trackedModel1.getId());
        assertEquals(workoutId, trackedModel.getWorkoutId());
        assertEquals(workoutId, trackedModel1.getWorkoutId());
    }

    @Test
    public void shouldGetAllTrackedWorkoutsWithDatePre() {
        int pageSize = 2;
        long workoutId = 0;
        String sortBy = "created";
        SortOrder sortOrder = SortOrder.ASC;
        DateFilter dateFilter = DateFilter.PRE;
        long date = dataLoader.getCreatedPost1();
        String userMail = user.getEmail();
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                userMail,
                0,
                pageSize,
                sortBy,
                sortOrder,
                dateFilter,
                date
        );

        ResponseEntity<List<TrackedWorkoutModel>> result = trackedWorkoutService.getAllTrackedWorkouts(workoutId, defaultFilterParams);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(result.getBody().isEmpty());
        assertEquals(pageSize, result.getBody().size());

        TrackedWorkout trackedFromDb = trackedWorkoutRepository.findById(result.getBody().get(0).getId()).get();
        TrackedWorkout trackedFromDb1 = trackedWorkoutRepository.findById(result.getBody().get(1).getId()).get();

        assertTrue(date > trackedFromDb.getCreated());
        assertTrue(date > trackedFromDb1.getCreated());
        assertTrue(trackedFromDb.getCreated() < trackedFromDb1.getCreated());
    }

    @Test
    public void shouldGetAllTrackedWorkoutsWithDatePost() {
        int pageSize = 2;
        long workoutId = 0;
        String sortBy = "created";
        SortOrder sortOrder = SortOrder.ASC;
        DateFilter dateFilter = DateFilter.POST;
        long date = dataLoader.getCreatedPre1();
        String userMail = user.getEmail();
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                userMail,
                0,
                pageSize,
                sortBy,
                sortOrder,
                dateFilter,
                date
        );

        ResponseEntity<List<TrackedWorkoutModel>> result = trackedWorkoutService.getAllTrackedWorkouts(workoutId, defaultFilterParams);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(result.getBody().isEmpty());
        assertEquals(pageSize, result.getBody().size());

        TrackedWorkout trackedFromDb = trackedWorkoutRepository.findById(result.getBody().get(0).getId()).get();
        TrackedWorkout trackedFromDb1 = trackedWorkoutRepository.findById(result.getBody().get(1).getId()).get();

        assertTrue(date < trackedFromDb.getCreated());
        assertTrue(date < trackedFromDb1.getCreated());
        assertTrue(trackedFromDb.getCreated() < trackedFromDb1.getCreated());
    }

    @Test
    public void shouldGetAllTrackedWorkoutsEmpty() {
        int pageSize = 2;
        long workoutId = 0;
        String sortBy = "created";
        SortOrder sortOrder = SortOrder.ASC;
        DateFilter dateFilter = DateFilter.PRE;
        long date = dataLoader.getCreatedPre2();
        String userMail = user.getEmail();
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                userMail,
                0,
                pageSize,
                sortBy,
                sortOrder,
                dateFilter,
                date
        );

        ResponseEntity<List<TrackedWorkoutModel>> result = trackedWorkoutService.getAllTrackedWorkouts(workoutId, defaultFilterParams);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertTrue(result.getBody().isEmpty());
        assertNotEquals(pageSize, result.getBody().size());
    }

    @Test
    public void shouldGetTrackedWorkout() {
        long trackedId = trackedWorkout.getId();
        String userMail = user.getEmail();
        TrackedWorkoutPageModel compareModel = new TrackedWorkoutPageModel(trackedWorkout);

        ResponseEntity<TrackedWorkoutPageModel> result = trackedWorkoutService.getTrackedWorkout(trackedId, userMail);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        TrackedWorkoutPageModel resultModel = result.getBody();
        assertEquals(compareModel.getId(), resultModel.getId());
        assertEquals(compareModel.getWorkoutId(), resultModel.getWorkoutId());
        assertEquals(compareModel.getStartTime(), resultModel.getStartTime());
        assertEquals(compareModel.getEndTime(), resultModel.getEndTime());
        assertEquals(compareModel.getExerciseMetrics().get(0).getId(), resultModel.getExerciseMetrics().get(0).getId());
        assertEquals(compareModel.getExerciseMetrics().get(1).getId(), resultModel.getExerciseMetrics().get(1).getId());
    }

    @Test
    public void shouldNotGetTrackedWorkoutDueInvalidId() {
        long trackedId = trackedWorkoutRepository.count() + 1;
        String userMail = user.getEmail();

        ResponseEntity<TrackedWorkoutPageModel> result = trackedWorkoutService.getTrackedWorkout(trackedId, userMail);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldUpdateTrackedWorkout() {
        long trackedId = trackedWorkout.getId();
        String userMail = user.getEmail();
        TrackedWorkout trackedWorkout1 = trackedWorkout;
        int metricsSizeBefore = trackedWorkout1.getExerciseMetrics().size();
        long updateTime = dataLoader.getCreatedMiddle();
        int updateIntValue = 22;
        EnduranceMetrics enduranceMetrics = (EnduranceMetrics) trackedWorkout1.getExerciseMetrics().get(1);
        enduranceMetrics.setBreakTimeInSeconds(updateIntValue);
        enduranceMetrics.setIntervals(updateIntValue);
        RepetitionMetrics repetitionMetrics = (RepetitionMetrics) trackedWorkout1.getExerciseMetrics().get(2);
        repetitionMetrics.setBreakTimeInSeconds(updateIntValue);
        repetitionMetrics.getReps().add(updateIntValue);
        trackedWorkout1.getExerciseMetrics().set(1, enduranceMetrics);
        trackedWorkout1.getExerciseMetrics().set(2, repetitionMetrics);
        trackedWorkout1.getExerciseMetrics().remove(0);
        trackedWorkout1.setStartTime(updateTime);
        trackedWorkout1.setEndTime(updateTime);
        TrackedWorkoutPageModel reqTracked = new TrackedWorkoutPageModel(trackedWorkout1);

        ResponseEntity<TrackedWorkoutPageModel> result = trackedWorkoutService.updateTrackedWorkout(trackedId, userMail, reqTracked);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        TrackedWorkoutPageModel resTracked = result.getBody();
        EnduranceMetricsModel metricsModel = (EnduranceMetricsModel) resTracked.getExerciseMetrics().get(0);
        RepetitionMetricsModel metricsModel1 = (RepetitionMetricsModel) resTracked.getExerciseMetrics().get(1);
        assertEquals(reqTracked.getId(), resTracked.getId());
        assertEquals(updateTime, resTracked.getStartTime());
        assertEquals(updateTime, resTracked.getEndTime());
        assertTrue(metricsSizeBefore > resTracked.getExerciseMetrics().size());
        assertEquals(enduranceMetrics.getId(), metricsModel.getId());
        assertEquals(updateIntValue, metricsModel.getBreakTimeInSeconds());
        assertEquals(updateIntValue, metricsModel.getIntervals());
        assertEquals(repetitionMetrics.getId(), metricsModel1.getId());
        assertEquals(updateIntValue, metricsModel1.getBreakTimeInSeconds());
        assertTrue(metricsModel1.getReps().contains(updateIntValue));
    }

    @Test
    public void shouldNotUpdateTrackedWorkoutDueDuplicateId() {
        long trackedId = trackedWorkout.getId();
        String userMail = user.getEmail();
        TrackedWorkout trackedWorkout1 = trackedWorkout;
        EnduranceMetrics enduranceMetrics = (EnduranceMetrics) trackedWorkout1.getExerciseMetrics().get(1);
        RepetitionMetrics repetitionMetrics = (RepetitionMetrics) trackedWorkout1.getExerciseMetrics().get(2);
        trackedWorkout1.getExerciseMetrics().set(1, enduranceMetrics);
        trackedWorkout1.getExerciseMetrics().set(2, repetitionMetrics);
        trackedWorkout1.getExerciseMetrics().remove(0);
        TrackedWorkoutPageModel reqTracked = new TrackedWorkoutPageModel(trackedWorkout1);
        reqTracked.getExerciseMetrics().get(1).setId(reqTracked.getExerciseMetrics().get(0).getId());

        ResponseEntity<TrackedWorkoutPageModel> result = trackedWorkoutService.updateTrackedWorkout(trackedId, userMail, reqTracked);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateTrackedWorkoutDueIdMismatch() {
        long trackedId = dataLoader.getTrackedWorkout2().getId();
        String userMail = user.getEmail();
        TrackedWorkoutPageModel reqTracked = new TrackedWorkoutPageModel(trackedWorkout);

        ResponseEntity<TrackedWorkoutPageModel> result = trackedWorkoutService.updateTrackedWorkout(trackedId, userMail, reqTracked);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateTrackedWorkoutDueInvalidMetricsId() {
        long trackedId = trackedWorkout.getId();
        String userMail = user.getEmail();
        long invalidMetricsId = metricsRepository.count() + 1;
        entityManager.detach(trackedWorkout.getExerciseMetrics().get(0));
        trackedWorkout.getExerciseMetrics().get(0).setId(invalidMetricsId);
        TrackedWorkoutPageModel reqTracked = new TrackedWorkoutPageModel(trackedWorkout);

        ResponseEntity<TrackedWorkoutPageModel> result = trackedWorkoutService.updateTrackedWorkout(trackedId, userMail, reqTracked);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldNotUpdateTrackedWorkoutDueInvalidId() {
        long trackedId = trackedWorkoutRepository.count() + 1;
        String userMail = user.getEmail();
        trackedWorkout.setId(trackedId);
        TrackedWorkoutPageModel reqTracked = new TrackedWorkoutPageModel(trackedWorkout);

        ResponseEntity<TrackedWorkoutPageModel> result = trackedWorkoutService.updateTrackedWorkout(trackedId, userMail, reqTracked);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldDeleteTrackedWorkout() {
        long trackedId = trackedWorkout.getId();
        String userMail = user.getEmail();
        long metricsId = trackedWorkout.getExerciseMetrics().get(0).getId();
        long metricsId1 = trackedWorkout.getExerciseMetrics().get(1).getId();
        long metricsId2 = trackedWorkout.getExerciseMetrics().get(2).getId();

        ResponseEntity response = trackedWorkoutService.deleteTrackedWorkout(trackedId, userMail);
        Optional<TrackedWorkout> trackedAfter = trackedWorkoutRepository.findById(trackedId);
        Optional<Metrics> metricsAfter = metricsRepository.findById(metricsId);
        Optional<Metrics> metricsAfter1 = metricsRepository.findById(metricsId1);
        Optional<Metrics> metricsAfter2 = metricsRepository.findById(metricsId2);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(trackedAfter.isEmpty());
        assertTrue(metricsAfter.isEmpty());
        assertTrue(metricsAfter1.isEmpty());
        assertTrue(metricsAfter2.isEmpty());
    }

    @Test
    public void shouldNotDeleteTrackedWorkoutDueInvalidId() {
        long trackedId = trackedWorkoutRepository.count() + 1;
        String userMail = user.getEmail();

        ResponseEntity response = trackedWorkoutService.deleteTrackedWorkout(trackedId, userMail);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

}
