package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.DataLoader;
import de.fherfurt.bravofit.storage.entities.TrackedWorkout;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.entities.WorkoutTracker;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.TrackedWorkoutPageModel;
import de.fherfurt.bravofit.storage.models.WorkoutTrackerModel;
import de.fherfurt.bravofit.storage.repositories.MetricsRepository;
import de.fherfurt.bravofit.storage.repositories.TrackedWorkoutRepository;
import de.fherfurt.bravofit.storage.repositories.WorkoutRepository;
import de.fherfurt.bravofit.storage.repositories.WorkoutTrackerRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
@SpringBootTest
public class WorkoutTrackerServiceTest {
    @Autowired
    private WorkoutTrackerService workoutTrackerService;
    @Autowired
    private WorkoutTrackerRepository workoutTrackerRepository;
    @Autowired
    private TrackedWorkoutRepository trackedWorkoutRepository;
    @Autowired
    private WorkoutRepository workoutRepository;
    @Autowired
    private MetricsRepository metricsRepository;
    @Autowired
    private DataLoader dataLoader;
    private User user;
    private Workout workout;
    private WorkoutTracker workoutTracker;
    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    public void beforeEach() {
        dataLoader.clearAll();
        dataLoader.fillAll();
        user = dataLoader.getUser1();
        workout = dataLoader.getWorkout1();
        workoutTracker = dataLoader.getWorkoutTracker1();
        entityManager.detach(workoutTracker);
    }

    @Test
    public void shouldGetWorkoutTracker() {
        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.getWorkoutTracker(user.getEmail());

        assertEquals(HttpStatus.OK, resultTracker.getStatusCode());
    }

    @Test
    public void shouldSetWorkoutTrackerScheduleOnce() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);

        assertEquals(HttpStatus.OK, resultTracker.getStatusCode());
        assertEquals(reqTracker.getWorkoutId(), resultTracker.getBody().getWorkoutId());
        assertEquals(reqTracker.isWorkoutIsOnce(), resultTracker.getBody().isWorkoutIsOnce());
    }

    @Test
    public void shouldSetWorkoutTrackerScheduleRecurring() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsRecurring(true);
        workoutTracker.setRecurringIntervalInDays(2);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);

        assertEquals(HttpStatus.OK, resultTracker.getStatusCode());
        WorkoutTrackerModel resTracker = resultTracker.getBody();
        assertEquals(reqTracker.getWorkoutId(), resTracker.getWorkoutId());
        assertEquals(reqTracker.isWorkoutIsRecurring(), resTracker.isWorkoutIsRecurring());
        assertEquals(reqTracker.getRecurringIntervalInDays(), resTracker.getRecurringIntervalInDays());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueNullWorkoutId() {
        workoutTracker.setCurrentWorkoutId(null);
        workoutTracker.setWorkoutIsRecurring(true);
        workoutTracker.setRecurringIntervalInDays(2);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.isWorkoutIsRecurring(), workoutTrackerFromDb.isWorkoutIsRecurring());
        assertNotEquals(reqTracker.getRecurringIntervalInDays(), workoutTrackerFromDb.getRecurringIntervalInDays());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueInvalidWorkoutId() {
        long invalidWorkoutId = workoutTrackerRepository.count() + 1;
        workoutTracker.setCurrentWorkoutId(invalidWorkoutId);
        workoutTracker.setWorkoutIsRecurring(true);
        workoutTracker.setRecurringIntervalInDays(2);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsRecurring(), workoutTrackerFromDb.isWorkoutIsRecurring());
        assertNotEquals(reqTracker.getRecurringIntervalInDays(), workoutTrackerFromDb.getRecurringIntervalInDays());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueOnceAndRecurring() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker.setWorkoutIsRecurring(true);
        workoutTracker.setRecurringIntervalInDays(2);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsOnce(), workoutTrackerFromDb.isWorkoutIsOnce());
        assertNotEquals(reqTracker.isWorkoutIsRecurring(), workoutTrackerFromDb.isWorkoutIsRecurring());
        assertNotEquals(reqTracker.getRecurringIntervalInDays(), workoutTrackerFromDb.getRecurringIntervalInDays());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueOnceAndRecurringConfigInterval() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker.setRecurringIntervalInDays(2);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsOnce(), workoutTrackerFromDb.isWorkoutIsOnce());
        assertNotEquals(reqTracker.getRecurringIntervalInDays(), workoutTrackerFromDb.getRecurringIntervalInDays());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueOnceAndRecurringConfigDays() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        List<DayOfWeek> dayOfWeekList = new ArrayList<>();
        dayOfWeekList.add(DayOfWeek.MONDAY);
        workoutTracker.setRecurringDaysOfWeek(dayOfWeekList);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsOnce(), workoutTrackerFromDb.isWorkoutIsOnce());
        assertTrue(workoutTrackerFromDb.getRecurringDaysOfWeek().isEmpty());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueRecurringConfigBoth() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsRecurring(true);
        List<DayOfWeek> dayOfWeekList = new ArrayList<>();
        dayOfWeekList.add(DayOfWeek.MONDAY);
        workoutTracker.setRecurringDaysOfWeek(dayOfWeekList);
        workoutTracker.setRecurringIntervalInDays(2);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsRecurring(), workoutTrackerFromDb.isWorkoutIsRecurring());
        assertTrue(workoutTrackerFromDb.getRecurringDaysOfWeek().isEmpty());
        assertNotEquals(reqTracker.getRecurringIntervalInDays(), workoutTrackerFromDb.getRecurringIntervalInDays());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueDoubleDays() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsRecurring(true);
        List<DayOfWeek> dayOfWeekList = new ArrayList<>();
        dayOfWeekList.add(DayOfWeek.MONDAY);
        dayOfWeekList.add(DayOfWeek.MONDAY);
        workoutTracker.setRecurringDaysOfWeek(dayOfWeekList);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsRecurring(), workoutTrackerFromDb.isWorkoutIsRecurring());
        assertTrue(workoutTrackerFromDb.getRecurringDaysOfWeek().isEmpty());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueSmallerInterval() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsRecurring(true);
        workoutTracker.setRecurringIntervalInDays(0);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsRecurring(), workoutTrackerFromDb.isWorkoutIsRecurring());
        assertNotEquals(reqTracker.getRecurringIntervalInDays(), workoutTrackerFromDb.getRecurringIntervalInDays());
    }

    @Test
    public void shouldNotSetWorkoutTrackerScheduleDueGreaterInterval() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsRecurring(true);
        workoutTracker.setRecurringIntervalInDays(31);
        WorkoutTrackerModel reqTracker = new WorkoutTrackerModel(workoutTracker);

        ResponseEntity<WorkoutTrackerModel> resultTracker = workoutTrackerService.setWorkoutTrackerSchedule(user.getEmail(), reqTracker);
        WorkoutTracker workoutTrackerFromDb = workoutTrackerRepository.findById(workoutTracker.getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, resultTracker.getStatusCode());
        assertNotEquals(reqTracker.getWorkoutId(), workoutTrackerFromDb.getCurrentWorkoutId());
        assertNotEquals(reqTracker.isWorkoutIsRecurring(), workoutTrackerFromDb.isWorkoutIsRecurring());
        assertNotEquals(reqTracker.getRecurringIntervalInDays(), workoutTrackerFromDb.getRecurringIntervalInDays());
    }

    @Test
    public void shouldCreateTrackedWorkout() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);

        ResponseEntity<TrackedWorkoutPageModel> resultTrackedWorkout = workoutTrackerService.createTrackedWorkout(user.getEmail(), workout.getId());
        WorkoutTracker updatedTracker = workoutTrackerRepository.findByCreatedBy(user);

        TrackedWorkoutPageModel resTrackedModel = resultTrackedWorkout.getBody();
        assertEquals(HttpStatus.ACCEPTED, resultTrackedWorkout.getStatusCode());
        assertEquals(workoutTracker.getCurrentWorkoutId(), resTrackedModel.getWorkoutId());
        assertEquals(workout.getId(), resTrackedModel.getWorkoutId());
        assertEquals(updatedTracker.getCurrentTrackedWorkoutId(), resTrackedModel.getId());
        assertNull(resTrackedModel.getEndTime());
        assertEquals(workout.getExerciseInOrder().size(), resTrackedModel.getExerciseMetrics().size());
        assertEquals(workout.getExerciseInOrder().get(0).getId(), resTrackedModel.getExerciseMetrics().get(0).getExerciseId());
        assertEquals(workout.getExerciseInOrder().get(1).getId(), resTrackedModel.getExerciseMetrics().get(1).getExerciseId());
        assertNotNull(resTrackedModel.getExerciseMetrics().get(0).getId());
        assertNotNull(resTrackedModel.getExerciseMetrics().get(1).getId());
    }

    @Test
    public void shouldNotCreateTrackedWorkoutDueInvalidWorkoutId() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);
        Long invalidWorkoutId = workoutRepository.count() + 1;
        long trackedWorkoutCountBefore = trackedWorkoutRepository.count();
        long metricsCountBefore = metricsRepository.count();

        ResponseEntity<TrackedWorkoutPageModel> resultTrackedWorkout = workoutTrackerService.createTrackedWorkout(user.getEmail(), invalidWorkoutId);
        WorkoutTracker updatedTracker = workoutTrackerRepository.findByCreatedBy(user);
        long trackedWorkoutCountAfter = trackedWorkoutRepository.count();
        long metricsCountAfter = metricsRepository.count();

        assertEquals(HttpStatus.BAD_REQUEST, resultTrackedWorkout.getStatusCode());
        assertEquals(workoutTracker.getCurrentTrackedWorkoutId(), updatedTracker.getCurrentTrackedWorkoutId());
        assertNull(updatedTracker.getCurrentTrackedWorkoutId());
        assertEquals(trackedWorkoutCountBefore, trackedWorkoutCountAfter);
        assertEquals(metricsCountBefore, metricsCountAfter);
    }

    @Test
    public void shouldEndTrackedWorkoutOnce() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);
        TrackedWorkoutPageModel startedTracked = workoutTrackerService.createTrackedWorkout(user.getEmail(), workout.getId()).getBody();
        WorkoutTracker updatedTracker = workoutTrackerRepository.findByCreatedBy(user);
        entityManager.detach(workoutTracker);
        startedTracked.getExerciseMetrics().get(0).setBreakTimeInSeconds(1);
        startedTracked.getExerciseMetrics().get(1).setBreakTimeInSeconds(2);

        ResponseEntity<WorkoutTrackerModel> result = workoutTrackerService.endTrackedWorkout(user.getEmail(), startedTracked);
        TrackedWorkout updatedTrackedWorkout = trackedWorkoutRepository.findById(startedTracked.getId()).get();
        Metrics updatedMetrics = metricsRepository.findById(startedTracked.getExerciseMetrics().get(0).getId()).get();
        Metrics updatedMetrics1 = metricsRepository.findById(startedTracked.getExerciseMetrics().get(1).getId()).get();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        WorkoutTrackerModel resultTracker = result.getBody();
        assertNull(resultTracker.getWorkoutId());
        assertNotEquals(workoutTracker.getCurrentWorkoutId(), resultTracker.getWorkoutId());
        assertFalse(resultTracker.isWorkoutIsOnce());
        assertNotEquals(workoutTracker.isWorkoutIsOnce(), resultTracker.isWorkoutIsOnce());
        assertNull(resultTracker.getTrackedWorkoutId());
        assertNotEquals(updatedTracker.getCurrentTrackedWorkoutId(), resultTracker.getTrackedWorkoutId());
        assertNotEquals(startedTracked.getEndTime(), updatedTrackedWorkout.getEndTime());
        assertEquals(startedTracked.getExerciseMetrics().get(0).getBreakTimeInSeconds(), updatedMetrics.getBreakTimeInSeconds());
        assertEquals(startedTracked.getExerciseMetrics().get(1).getBreakTimeInSeconds(), updatedMetrics1.getBreakTimeInSeconds());
    }

    @Test
    public void shouldEndTrackedWorkoutRecurringInterval() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsRecurring(true);
        workoutTracker.setRecurringIntervalInDays(2);
        workoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);
        TrackedWorkoutPageModel startedTracked = workoutTrackerService.createTrackedWorkout(user.getEmail(), workout.getId()).getBody();
        WorkoutTracker updatedTracker = workoutTrackerRepository.findByCreatedBy(user);
        entityManager.detach(workoutTracker);
        startedTracked.getExerciseMetrics().get(0).setBreakTimeInSeconds(1);
        startedTracked.getExerciseMetrics().get(1).setBreakTimeInSeconds(2);

        ResponseEntity<WorkoutTrackerModel> result = workoutTrackerService.endTrackedWorkout(user.getEmail(), startedTracked);
        TrackedWorkout updatedTrackedWorkout = trackedWorkoutRepository.findById(startedTracked.getId()).get();
        Metrics updatedMetrics = metricsRepository.findById(startedTracked.getExerciseMetrics().get(0).getId()).get();
        Metrics updatedMetrics1 = metricsRepository.findById(startedTracked.getExerciseMetrics().get(1).getId()).get();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        WorkoutTrackerModel resultTracker = result.getBody();
        assertEquals(updatedTracker.getCurrentWorkoutId(), resultTracker.getWorkoutId());
        assertNull(resultTracker.getTrackedWorkoutId());
        assertNotEquals(updatedTracker.getCurrentTrackedWorkoutId(), resultTracker.getTrackedWorkoutId());
        assertNotEquals(startedTracked.getEndTime(), updatedTrackedWorkout.getEndTime());
        assertEquals(startedTracked.getExerciseMetrics().get(0).getBreakTimeInSeconds(), updatedMetrics.getBreakTimeInSeconds());
        assertEquals(startedTracked.getExerciseMetrics().get(1).getBreakTimeInSeconds(), updatedMetrics1.getBreakTimeInSeconds());
        assertEquals(updatedTracker.getRecurringIntervalInDays(), resultTracker.getRecurringIntervalInDays());
        assertNotEquals(updatedTracker.getNextIntervalDay(), resultTracker.getNextIntervalDay());
        assertTrue(System.currentTimeMillis() < resultTracker.getNextIntervalDay());
    }

    @Test
    public void shouldNotEndTrackedWorkoutDueTrackedIdMismatch() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);
        TrackedWorkoutPageModel startedTracked = workoutTrackerService.createTrackedWorkout(user.getEmail(), workout.getId()).getBody();
        WorkoutTracker updatedTracker = workoutTrackerRepository.findByCreatedBy(user);
        entityManager.detach(workoutTracker);
        startedTracked.getExerciseMetrics().get(0).setBreakTimeInSeconds(1);
        startedTracked.getExerciseMetrics().get(1).setBreakTimeInSeconds(2);
        startedTracked.setId(dataLoader.getTrackedWorkout2().getId());

        ResponseEntity<WorkoutTrackerModel> result = workoutTrackerService.endTrackedWorkout(user.getEmail(), startedTracked);
        WorkoutTracker resultTracker = workoutTrackerRepository.findByCreatedBy(user);
        TrackedWorkout updatedTrackedWorkout = trackedWorkoutRepository.findById(startedTracked.getId()).get();
        Metrics updatedMetrics = metricsRepository.findById(startedTracked.getExerciseMetrics().get(0).getId()).get();
        Metrics updatedMetrics1 = metricsRepository.findById(startedTracked.getExerciseMetrics().get(1).getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals(updatedTracker.getCurrentWorkoutId(), resultTracker.getCurrentWorkoutId());
        assertEquals(updatedTracker.isWorkoutIsOnce(), resultTracker.isWorkoutIsOnce());
        assertEquals(updatedTracker.getCurrentTrackedWorkoutId(), resultTracker.getCurrentTrackedWorkoutId());
        assertEquals(startedTracked.getEndTime(), updatedTrackedWorkout.getEndTime());
        assertNotEquals(startedTracked.getExerciseMetrics().get(0).getBreakTimeInSeconds(), updatedMetrics.getBreakTimeInSeconds());
        assertNotEquals(startedTracked.getExerciseMetrics().get(1).getBreakTimeInSeconds(), updatedMetrics1.getBreakTimeInSeconds());
    }

    @Test
    public void shouldNotEndTrackedWorkoutDueNonexistentTrackedWorkout() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);
        TrackedWorkoutPageModel startedTracked = workoutTrackerService.createTrackedWorkout(user.getEmail(), workout.getId()).getBody();
        WorkoutTracker updatedTracker = workoutTrackerRepository.findByCreatedBy(user);
        entityManager.detach(workoutTracker);
        startedTracked.getExerciseMetrics().get(0).setBreakTimeInSeconds(1);
        startedTracked.getExerciseMetrics().get(1).setBreakTimeInSeconds(2);
        Long originalId = startedTracked.getId();
        Long invalidId = trackedWorkoutRepository.count() + 1;
        startedTracked.setId(invalidId);

        ResponseEntity<WorkoutTrackerModel> result = workoutTrackerService.endTrackedWorkout(user.getEmail(), startedTracked);
        WorkoutTracker resultTracker = workoutTrackerRepository.findByCreatedBy(user);
        TrackedWorkout updatedTrackedWorkout = trackedWorkoutRepository.findById(originalId).get();
        Metrics updatedMetrics = metricsRepository.findById(startedTracked.getExerciseMetrics().get(0).getId()).get();
        Metrics updatedMetrics1 = metricsRepository.findById(startedTracked.getExerciseMetrics().get(1).getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals(updatedTracker.getCurrentWorkoutId(), resultTracker.getCurrentWorkoutId());
        assertEquals(updatedTracker.isWorkoutIsOnce(), resultTracker.isWorkoutIsOnce());
        assertEquals(updatedTracker.getCurrentTrackedWorkoutId(), resultTracker.getCurrentTrackedWorkoutId());
        assertEquals(startedTracked.getEndTime(), updatedTrackedWorkout.getEndTime());
        assertNotEquals(startedTracked.getExerciseMetrics().get(0).getBreakTimeInSeconds(), updatedMetrics.getBreakTimeInSeconds());
        assertNotEquals(startedTracked.getExerciseMetrics().get(1).getBreakTimeInSeconds(), updatedMetrics1.getBreakTimeInSeconds());
    }

    @Test
    public void shouldNotEndTrackedWorkoutDueInvalidMetric() {
        workoutTracker.setCurrentWorkoutId(workout.getId());
        workoutTracker.setWorkoutIsOnce(true);
        workoutTracker = workoutTrackerRepository.saveAndFlush(workoutTracker);
        TrackedWorkoutPageModel startedTracked = workoutTrackerService.createTrackedWorkout(user.getEmail(), workout.getId()).getBody();
        WorkoutTracker updatedTracker = workoutTrackerRepository.findByCreatedBy(user);
        entityManager.detach(workoutTracker);
        startedTracked.getExerciseMetrics().get(0).setBreakTimeInSeconds(1);
        long invalidMetricsId = metricsRepository.count() + 1;
        startedTracked.getExerciseMetrics().get(1).setId(invalidMetricsId);

        ResponseEntity<WorkoutTrackerModel> result = workoutTrackerService.endTrackedWorkout(user.getEmail(), startedTracked);
        WorkoutTracker resultTracker = workoutTrackerRepository.findByCreatedBy(user);
        TrackedWorkout updatedTrackedWorkout = trackedWorkoutRepository.findById(startedTracked.getId()).get();
        Metrics updatedMetrics = metricsRepository.findById(startedTracked.getExerciseMetrics().get(0).getId()).get();

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals(updatedTracker.getCurrentWorkoutId(), resultTracker.getCurrentWorkoutId());
        assertEquals(updatedTracker.isWorkoutIsOnce(), resultTracker.isWorkoutIsOnce());
        assertEquals(updatedTracker.getCurrentTrackedWorkoutId(), resultTracker.getCurrentTrackedWorkoutId());
        assertEquals(startedTracked.getEndTime(), updatedTrackedWorkout.getEndTime());
        assertNotEquals(startedTracked.getExerciseMetrics().get(0).getBreakTimeInSeconds(), updatedMetrics.getBreakTimeInSeconds());
    }
}
