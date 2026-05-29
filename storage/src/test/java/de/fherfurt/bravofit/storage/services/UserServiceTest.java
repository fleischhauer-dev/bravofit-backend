package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.DataLoader;
import de.fherfurt.bravofit.storage.entities.*;
import de.fherfurt.bravofit.storage.entities.metrics.Metrics;
import de.fherfurt.bravofit.storage.models.UserCreateModel;
import de.fherfurt.bravofit.storage.models.UserModel;
import de.fherfurt.bravofit.storage.models.UserUpdateModel;
import de.fherfurt.bravofit.storage.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
@SpringBootTest
public class UserServiceTest {
    @Autowired
    private DataLoader dataLoader;
    @Autowired
    private WorkoutTrackerRepository workoutTrackerRepository;
    @Autowired
    private TrackedWorkoutRepository trackedWorkoutRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private WorkoutRepository workoutRepository;
    @Autowired
    private MetricsRepository metricsRepository;
    @Autowired
    private ExerciseRepository exerciseRepository;
    @Autowired
    private TagRepository tagRepository;
    @Autowired
    private UserService userService;
    private User user;
    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    public void beforeEach() {
        dataLoader.clearAll();
        dataLoader.fillAll();
        user = dataLoader.getUser1();
        entityManager.detach(user);
    }

    @Test
    public void shouldCreateUser() {
        String email = "test@me.com";
        String pwd = "no_here";
        UserCreateModel createModel = new UserCreateModel(email, pwd);

        ResponseEntity<UserModel> response = userService.createUser(createModel);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        UserModel resModel = response.getBody();
        assertNotNull(resModel.getId());
        assertEquals(email, resModel.getEmail());
    }

    @Test
    public void shouldNotCreateUserDueDuplicateMail() {
        String email = user.getEmail();
        String pwd = "no_here";
        UserCreateModel createModel = new UserCreateModel(email, pwd);

        ResponseEntity<UserModel> response = userService.createUser(createModel);
        User userFromDb = userRepository.findByEmail(email);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(userFromDb);
    }

    @Test
    public void shouldLoginUser() {
        String mail = user.getEmail();
        String pwd = user.getPassword();
        UserCreateModel loginModel = new UserCreateModel(mail, pwd);
        long lastLoginBefore = user.getLastLogin();

        ResponseEntity<UserModel> response = userService.loginUser(loginModel);
        User userFromDb = userRepository.findByEmail(mail);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(lastLoginBefore < userFromDb.getLastLogin());
        assertEquals(mail, response.getBody().getEmail());
    }

    @Test
    public void shouldNotLoginUserDueUserNonExist() {
        String email = "test@me.com";
        String pwd = "no_here";
        UserCreateModel loginModel = new UserCreateModel(email, pwd);

        ResponseEntity<UserModel> response = userService.loginUser(loginModel);
        User userFromDb = userRepository.findByEmail(email);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(userFromDb);
    }

    @Test
    public void shouldNotLoginUserDuePwdMismatch() {
        String email = user.getEmail();
        String pwd = "no_here";
        UserCreateModel loginModel = new UserCreateModel(email, pwd);

        ResponseEntity<UserModel> response = userService.loginUser(loginModel);
        User userFromDb = userRepository.findByEmail(email);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotEquals(pwd, userFromDb.getPassword());
    }

    @Test
    public void shouldGetUser() {
        String mail = user.getEmail();

        ResponseEntity<UserModel> response = userService.getUser(mail);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        UserModel resModel = response.getBody();
        assertEquals(mail, resModel.getEmail());
        assertNotNull(resModel.getId());
    }

    @Test
    public void shouldUpdateUser() {
        String updateMail = "not@here.com";
        String updatePwd = "notHereAnymore";
        String oldMail = user.getEmail();
        String oldPwd = user.getPassword();
        UserUpdateModel updateModel = new UserUpdateModel();
        updateModel.setEmail(updateMail);
        updateModel.setPassword(updatePwd);

        ResponseEntity<UserModel> response = userService.updateUser(oldMail, updateModel);
        User userFromDb = userRepository.findByEmail(updateMail);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        UserModel resModel = response.getBody();
        assertNotEquals(oldMail, resModel.getEmail());
        assertEquals(updateMail, resModel.getEmail());
        assertNotEquals(oldPwd, updatePwd);
        assertEquals(updatePwd, userFromDb.getPassword());
    }

    @Test
    public void shouldNotUpdateUserDueBlank() {
        String updateMail = "";
        String updatePwd = "";
        String oldMail = user.getEmail();
        String oldPwd = user.getPassword();
        UserUpdateModel updateModel = new UserUpdateModel();
        updateModel.setEmail(updateMail);
        updateModel.setPassword(updatePwd);

        ResponseEntity<UserModel> response = userService.updateUser(oldMail, updateModel);
        User userFromDb = userRepository.findByEmail(oldMail);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        UserModel resModel = response.getBody();
        assertEquals(oldMail, resModel.getEmail());
        assertNotEquals(updateMail, resModel.getEmail());
        assertNotEquals(oldPwd, updatePwd);
        assertEquals(oldPwd, userFromDb.getPassword());
    }

    @Test
    public void shouldDeleteUser() {
        String mail = user.getEmail();
        long workoutTrackerId = dataLoader.getWorkoutTracker1().getId();
        long metricsId = dataLoader.getMetrics1().getId();
        long trackedWorkoutId = dataLoader.getTrackedWorkout1().getId();
        long workoutId = dataLoader.getWorkout1().getId();
        long exerciseId = dataLoader.getExercise1().getId();
        long tagId = dataLoader.getTag1().getId();

        ResponseEntity response = userService.deleteUser(mail);
        Optional<User> userFromDb = userRepository.findById(user.getId());
        Optional<WorkoutTracker> workoutTracker = workoutTrackerRepository.findById(workoutTrackerId);
        Optional<Metrics> metrics = metricsRepository.findById(metricsId);
        Optional<TrackedWorkout> trackedWorkout = trackedWorkoutRepository.findById(trackedWorkoutId);
        Optional<Workout> workout = workoutRepository.findById(workoutId);
        Optional<Exercise> exercise = exerciseRepository.findById(exerciseId);
        Optional<Tag> tag = tagRepository.findById(tagId);


        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(userFromDb.isEmpty());
        assertTrue(workoutTracker.isEmpty());
        assertTrue(metrics.isEmpty());
        assertTrue(trackedWorkout.isEmpty());
        assertTrue(workout.isEmpty());
        assertTrue(exercise.isEmpty());
        assertTrue(tag.isEmpty());
    }
}
