package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.WorkoutTracker;
import de.fherfurt.bravofit.storage.models.UserCreateModel;
import de.fherfurt.bravofit.storage.models.UserModel;
import de.fherfurt.bravofit.storage.models.UserUpdateModel;
import de.fherfurt.bravofit.storage.repositories.*;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * Service class for managing and interacting with user data.
 *
 * @author @em4167al
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final WorkoutTrackerRepository workoutTrackerRepository;
    private final TagRepository tagRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutRepository workoutRepository;
    private final TrackedWorkoutRepository trackedWorkoutRepository;
    private final MetricsRepository metricsRepository;

    public UserService(UserRepository userRepository, WorkoutTrackerRepository workoutTrackerRepository, TagRepository tagRepository, ExerciseRepository exerciseRepository, WorkoutRepository workoutRepository, TrackedWorkoutRepository trackedWorkoutRepository, MetricsRepository metricsRepository) {
        this.userRepository = userRepository;
        this.workoutTrackerRepository = workoutTrackerRepository;
        this.tagRepository = tagRepository;
        this.exerciseRepository = exerciseRepository;
        this.workoutRepository = workoutRepository;
        this.trackedWorkoutRepository = trackedWorkoutRepository;
        this.metricsRepository = metricsRepository;
    }

    /**
     * Creates a new user.
     *
     * @param userToCreate The user data for creation.
     * @return A ResponseEntity containing the newly created UserModel with status code ok.
     */
    public ResponseEntity<UserModel> createUser(UserCreateModel userToCreate) {
        User userFromDb = userRepository.findByEmail(userToCreate.getEmail());
        if (userFromDb != null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        User user = new User(
                userToCreate.getEmail(),
                userToCreate.getPassword()
        );
        User createdUser = userRepository.saveAndFlush(user);
        WorkoutTracker workoutTracker = new WorkoutTracker(
                createdUser
        );
        workoutTrackerRepository.saveAndFlush(workoutTracker);

        return ResponseEntity
                .accepted()
                .body(new UserModel(createdUser));
    }

    /**
     * Handles user login.
     *
     * @param userToLogin The user data for login.
     * @return A ResponseEntity containing the requested UserModel with status code ok if login is successful, otherwise status code bad request.
     */
    public ResponseEntity<UserModel> loginUser(UserCreateModel userToLogin) {
        User userFromDb = userRepository.findByEmail(userToLogin.getEmail());

        if (userFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        if (userFromDb.getPassword().equals(userToLogin.getPassword())) {
            userFromDb.setLastLogin(System.currentTimeMillis());
            userRepository.saveAndFlush(userFromDb);
            return ResponseEntity
                    .ok()
                    .body(new UserModel(userFromDb));
        } else {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
    }

    /**
     * Retrieves a single user by its email.
     *
     * @param email The email of the user.
     * @return A ResponseEntity containing the requested UserModel with status code ok.
     */
    public ResponseEntity<UserModel> getUser(String email) {
        User userFromDb = userRepository.findByEmail(email);
        return ResponseEntity
                .ok()
                .body(new UserModel(userFromDb));
    }

    /**
     * Updates an existing user.
     *
     * @param email             The email of the user to update.
     * @param userModelToUpdate The updated user data.
     * @return A ResponseEntity containing the updated UserModel with status code ok.
     */
    public ResponseEntity<UserModel> updateUser(String email, UserUpdateModel userModelToUpdate) {
        User userFromDb = userRepository.findByEmail(email);

        User user = new User(
                userFromDb.getId(),
                userFromDb.getCreated(),
                userFromDb.getUpdated(),
                userFromDb.getEmail(),
                userFromDb.getPassword(),
                userFromDb.isActiveFlag(),
                userFromDb.getLastLogin(),
                userFromDb.getTagList(),
                userFromDb.getExerciseList(),
                userFromDb.getWorkoutList(),
                userFromDb.getTrackedWorkoutList(),
                userFromDb.getMetricsList(),
                userFromDb.getWorkoutTracker()
        );
        String newEmail = userModelToUpdate.getEmail();
        String newPwd = userModelToUpdate.getPassword();
        if ((newEmail != null) && !newEmail.isBlank()) {
            user.setEmail(newEmail);
        }
        if ((newPwd != null) && !newPwd.isBlank()) {
            user.setPassword(newPwd);
        }
        User updatedUser = userRepository.saveAndFlush(user);

        return ResponseEntity
                .ok()
                .body(new UserModel(updatedUser));
    }

    /**
     * Deletes a user.
     *
     * @param email The email of the user to delete.
     * @return A ResponseEntity with status code ok.
     */
    @Transactional
    public ResponseEntity deleteUser(String email) {
        User userToDelete = userRepository.findByEmail(email);

        workoutTrackerRepository.deleteByCreatedBy(userToDelete);
        metricsRepository.deleteAllByCreatedBy(userToDelete);
        trackedWorkoutRepository.deleteAllByCreatedBy(userToDelete);
        workoutRepository.deleteAllByCreatedBy(userToDelete);
        exerciseRepository.deleteAllByCreatedBy(userToDelete);
        tagRepository.deleteAllByCreatedBy(userToDelete);
        userRepository.deleteByEmail(email);

        return ResponseEntity
                .ok()
                .build();
    }
}
