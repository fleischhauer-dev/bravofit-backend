package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.DataLoader;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.enums.MetricsType;
import de.fherfurt.bravofit.storage.entities.enums.exerciseEnum.ExerciseType;
import de.fherfurt.bravofit.storage.entities.metrics.EnduranceMetrics;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.entities.metrics.RepetitionMetrics;
import de.fherfurt.bravofit.storage.models.metrics.EnduranceMetricsModel;
import de.fherfurt.bravofit.storage.models.metrics.MetricsModel;
import de.fherfurt.bravofit.storage.repositories.ExerciseRepository;
import de.fherfurt.bravofit.storage.repositories.MetricsRepository;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.MetricsFilterParams;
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

@Transactional
@SpringBootTest
public class MetricsServiceTest {
    @Autowired
    private MetricsService metricsService;
    @Autowired
    private MetricsRepository metricsRepository;
    @Autowired
    private ExerciseRepository exerciseRepository;
    @Autowired
    private DataLoader dataLoader;
    private User user;
    private Metrics metrics;
    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    public void beforeEach() {
        dataLoader.clearAll();
        dataLoader.fillAll();
        user = dataLoader.getUser1();
        metrics = dataLoader.getQueryMetric();
        entityManager.detach(metrics);
    }

    @Test
    public void shouldGetAllMetricsPage1() {
        int pageSize = 1;
        long date = metrics.getCreated();
        ExerciseType exerciseType = ExerciseType.ENDURANCE;
        MetricsType metricsType = MetricsType.TRACKED;
        int durationInMinutes = 5;
        int intervals = 5;
        int breakTimeInSeconds = 5;
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                pageSize,
                "id",
                SortOrder.ASC,
                DateFilter.POST,
                date
        );
        MetricsFilterParams metricsFilterParams = new MetricsFilterParams(
                (long) 0,
                breakTimeInSeconds,
                exerciseType,
                metricsType,
                durationInMinutes,
                intervals,
                0,
                0,
                -1f
        );

        ResponseEntity<List<MetricsModel>> result = metricsService.getAllMetrics(defaultFilterParams, metricsFilterParams);
        List<MetricsModel> resultBody = result.getBody();
        long metricsCount = metricsRepository.count();
        EnduranceMetrics metrics1 = (EnduranceMetrics) metricsRepository.findById(resultBody.get(0).getId()).get();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(resultBody.isEmpty());
        assertEquals(pageSize, resultBody.size());
        assertTrue(resultBody.size() < metricsCount);
        assertTrue(date < metrics1.getCreated());
        assertEquals(exerciseType, metrics1.getExercise().getType());
        assertEquals(metricsType, metrics1.getType());
        assertEquals(durationInMinutes, metrics1.getDurationInMinutes());
        assertEquals(intervals, metrics1.getIntervals());
        assertEquals(breakTimeInSeconds, metrics1.getBreakTimeInSeconds());
    }

    @Test
    public void shouldGetAllMetricsPage2() {
        int pageSize = 2;
        long date = dataLoader.getCreatedPost2();
        ExerciseType exerciseType = ExerciseType.ENDURANCE;
        MetricsType metricsType = MetricsType.TRACKED;
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                pageSize,
                "breakTimeInSeconds",
                SortOrder.DESC,
                DateFilter.PRE,
                date
        );
        DefaultFilterParams defaultFilterParamsPage2 = new DefaultFilterParams(
                user.getEmail(),
                1,
                pageSize,
                "breakTimeInSeconds",
                SortOrder.DESC,
                DateFilter.PRE,
                date
        );
        MetricsFilterParams metricsFilterParams = new MetricsFilterParams(
                (long) 0,
                -1,
                exerciseType,
                metricsType,
                -1,
                0,
                0,
                0,
                -1f
        );

        ResponseEntity<List<MetricsModel>> result = metricsService.getAllMetrics(defaultFilterParams, metricsFilterParams);
        ResponseEntity<List<MetricsModel>> resultPage2 = metricsService.getAllMetrics(defaultFilterParamsPage2, metricsFilterParams);

        List<MetricsModel> resultBody = result.getBody();
        List<MetricsModel> resultBody2 = resultPage2.getBody();
        long metricsCount = metricsRepository.count();
        Metrics metrics1 = metricsRepository.findById(resultBody.get(0).getId()).get();
        Metrics metrics2 = metricsRepository.findById(resultBody.get(1).getId()).get();
        Metrics metrics3 = metricsRepository.findById(resultBody2.get(0).getId()).get();
        Metrics metrics4 = metricsRepository.findById(resultBody2.get(1).getId()).get();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(resultBody.isEmpty());
        assertFalse(resultBody2.isEmpty());
        assertEquals(pageSize, resultBody.size());
        assertTrue(resultBody.size() < metricsCount);
        assertEquals(resultBody.size(), resultBody2.size());

        assertTrue(resultBody.get(0).getBreakTimeInSeconds() > resultBody2.get(1).getBreakTimeInSeconds());

        assertTrue(date > metrics1.getCreated());
        assertTrue(date > metrics2.getCreated());
        assertTrue(date > metrics3.getCreated());
        assertTrue(date > metrics4.getCreated());

        assertEquals(exerciseType, metrics1.getExercise().getType());
        assertEquals(exerciseType, metrics2.getExercise().getType());
        assertEquals(exerciseType, metrics3.getExercise().getType());
        assertEquals(exerciseType, metrics4.getExercise().getType());
    }

    @Test
    public void shouldGetAllMetricsWithMetricsAllAndRepetitionFilter() {
        int pageSize = 2;
        long date = 0;
        long exerciseId = dataLoader.getExercise2().getId();
        int sets = 1;
        int rep = 2;
        float weight = 1;
        ExerciseType exerciseType = ExerciseType.REPETITION;
        MetricsType metricsType = MetricsType.ALL;
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                pageSize,
                "id",
                SortOrder.ASC,
                DateFilter.POST,
                date
        );
        MetricsFilterParams metricsFilterParams = new MetricsFilterParams(
                exerciseId,
                -1,
                exerciseType,
                metricsType,
                -1,
                0,
                sets,
                rep,
                weight
        );


        ResponseEntity<List<MetricsModel>> result = metricsService.getAllMetrics(defaultFilterParams, metricsFilterParams);
        List<MetricsModel> resultBody = result.getBody();
        List<Metrics> test = metricsRepository.findAll();
        long metricsCount = metricsRepository.count();
        RepetitionMetrics metrics1 = (RepetitionMetrics) metricsRepository.findById(resultBody.get(0).getId()).get();
        RepetitionMetrics metrics2 = (RepetitionMetrics) metricsRepository.findById(resultBody.get(1).getId()).get();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertFalse(resultBody.isEmpty());
        assertEquals(pageSize, resultBody.size());
        assertTrue(resultBody.size() < metricsCount);
        assertTrue(resultBody.get(0).getId() < resultBody.get(1).getId());

        assertEquals(exerciseType, metrics1.getExercise().getType());
        assertEquals(exerciseType, metrics2.getExercise().getType());

        assertEquals(MetricsType.GOAL, metrics1.getType());
        assertEquals(MetricsType.TRACKED, metrics2.getType());

        assertEquals(exerciseId, metrics1.getExercise().getId());
        assertEquals(exerciseId, metrics2.getExercise().getId());

        assertEquals(sets, metrics1.getSets());
        assertEquals(sets, metrics2.getSets());

        assertTrue(metrics1.getReps().contains(rep));
        assertTrue(metrics2.getReps().contains(rep));

        assertTrue(metrics1.getWeightsInKg().contains(weight));
        assertTrue(metrics2.getWeightsInKg().contains(weight));
    }

    @Test
    public void shouldGetAllMetricsEmptyResponseDueInvalidExerciseId() {
        int pageSize = 2;
        long date = dataLoader.getCreatedMiddle();
        long exerciseId = exerciseRepository.count() + 1;
        ExerciseType exerciseType = ExerciseType.NO_FILTER;
        MetricsType metricsType = MetricsType.GOAL;
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(
                user.getEmail(),
                0,
                pageSize,
                "id",
                SortOrder.ASC,
                DateFilter.PRE,
                date
        );
        MetricsFilterParams metricsFilterParams = new MetricsFilterParams(
                exerciseId,
                -1,
                exerciseType,
                metricsType,
                -1,
                0,
                0,
                0,
                -1f
        );

        ResponseEntity<List<MetricsModel>> result = metricsService.getAllMetrics(defaultFilterParams, metricsFilterParams);
        List<MetricsModel> resultBody = result.getBody();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertTrue(resultBody.isEmpty());
    }

    @Test
    public void shouldGetMetrics() {
        long metricsId = metrics.getId();
        String userMail = user.getEmail();
        EnduranceMetrics metrics1 = (EnduranceMetrics) metricsRepository.findById(metricsId).get();

        ResponseEntity<MetricsModel> result = metricsService.getMetrics(metricsId, userMail);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        EnduranceMetricsModel resultModel = (EnduranceMetricsModel) result.getBody();
        assertEquals(metricsId, resultModel.getId());
        assertEquals(metrics1.getDurationInMinutes(), resultModel.getDurationInMinutes());
        assertEquals(metrics1.getIntervals(), resultModel.getIntervals());
        assertEquals(metrics1.getExercise().getId(), resultModel.getExerciseId());
        assertEquals(metrics1.getBreakTimeInSeconds(), resultModel.getBreakTimeInSeconds());
    }

    @Test
    public void shouldNotGetMetricsDueInvalidId() {
        long metricsId = metricsRepository.count() + 1;
        String userMail = user.getEmail();

        ResponseEntity<MetricsModel> result = metricsService.getMetrics(metricsId, userMail);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    public void shouldUpdateMetrics() {
        long metricsId = metrics.getId();
        String userMail = user.getEmail();
        entityManager.detach(metrics);
        EnduranceMetrics metrics1 = (EnduranceMetrics) metrics;
        metrics1.setIntervals(22);
        metrics1.setDurationInMinutes(23);
        metrics1.setBreakTimeInSeconds(24);
        MetricsModel reqMetrics = new EnduranceMetricsModel(metrics1);

        ResponseEntity<MetricsModel> resultMetrics = metricsService.updateMetrics(metricsId, userMail, reqMetrics);

        assertEquals(HttpStatus.OK, resultMetrics.getStatusCode());
        EnduranceMetricsModel resMetrics = (EnduranceMetricsModel) resultMetrics.getBody();
        assertEquals(metrics1.getId(), resMetrics.getId());
        assertEquals(metrics1.getIntervals(), resMetrics.getIntervals());
        assertEquals(metrics1.getDurationInMinutes(), resMetrics.getDurationInMinutes());
        assertEquals(metrics1.getBreakTimeInSeconds(), resMetrics.getBreakTimeInSeconds());
    }

    @Test
    public void shouldNotUpdateMetricsDueIdMismatch() {
        long metricsId = metricsRepository.count() + 1;
        String userMail = user.getEmail();
        MetricsModel reqMetrics = new EnduranceMetricsModel((EnduranceMetrics) metrics);

        ResponseEntity<MetricsModel> resultMetrics = metricsService.updateMetrics(metricsId, userMail, reqMetrics);

        assertEquals(HttpStatus.BAD_REQUEST, resultMetrics.getStatusCode());
    }

    @Test
    public void shouldNotUpdateMetricsDueInvalidId() {
        long metricsId = metricsRepository.count() + 1;
        String userMail = user.getEmail();
        EnduranceMetrics metrics1 = (EnduranceMetrics) metrics;
        MetricsModel reqMetrics = new EnduranceMetricsModel(metrics1);

        ResponseEntity<MetricsModel> resultMetrics = metricsService.updateMetrics(metricsId, userMail, reqMetrics);

        assertEquals(HttpStatus.BAD_REQUEST, resultMetrics.getStatusCode());
    }

    @Test
    public void shouldDeleteMetrics() {
        long metricsId = metrics.getId();
        String userMail = user.getEmail();

        ResponseEntity response = metricsService.deleteMetrics(metricsId, userMail);
        Optional<Metrics> metricsFromDb = metricsRepository.findById(metricsId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(metricsFromDb.isEmpty());
    }

    @Test
    public void shouldNotDeleteMetricsDueInvalidId() {
        long metricsId = metricsRepository.count() + 1;
        String userMail = user.getEmail();

        ResponseEntity response = metricsService.deleteMetrics(metricsId, userMail);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
