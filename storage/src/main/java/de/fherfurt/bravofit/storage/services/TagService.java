package de.fherfurt.bravofit.storage.services;

import de.fherfurt.bravofit.storage.entities.Exercise;
import de.fherfurt.bravofit.storage.entities.Tag;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.entities.Workout;
import de.fherfurt.bravofit.storage.models.TagCreateModel;
import de.fherfurt.bravofit.storage.models.TagModel;
import de.fherfurt.bravofit.storage.repositories.ExerciseRepository;
import de.fherfurt.bravofit.storage.repositories.TagRepository;
import de.fherfurt.bravofit.storage.repositories.UserRepository;
import de.fherfurt.bravofit.storage.repositories.WorkoutRepository;
import de.fherfurt.bravofit.storage.services.helper.PaginationHelper;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import de.fherfurt.bravofit.storage.services.helper.specifications.DefaultSpecifications;
import de.fherfurt.bravofit.storage.services.helper.specifications.TagSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service class for managing and interacting with tag data.
 *
 * @author @em4167al
 */
@Service
public class TagService {
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutRepository workoutRepository;

    public TagService(TagRepository tagRepository, UserRepository userRepository, ExerciseRepository exerciseRepository, WorkoutRepository workoutRepository) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
        this.workoutRepository = workoutRepository;
    }

    /**
     * Retrieves a list of tags based on tag name and filter parameters.
     *
     * @param name                The name of the tag.
     * @param defaultFilterParams The default filter parameters for pagination and sorting.
     * @return A ResponseEntity containing a list of tags with status code ok.
     */
    public ResponseEntity<List<TagModel>> getAllTags(String name, DefaultFilterParams defaultFilterParams) {
        Pageable pageable = PaginationHelper.createPageable(
                defaultFilterParams.getPageNumber(),
                defaultFilterParams.getPageSize(),
                defaultFilterParams.getSortBy(),
                defaultFilterParams.getSortOder());

        Specification<Tag> filter = Specification
                .where(TagSpecifications.withName(name))
                .and(DefaultSpecifications.withDateFilter(defaultFilterParams.getDateFilter(), defaultFilterParams.getDate()))
                .and(DefaultSpecifications.withCreatedByEmail(defaultFilterParams.getEmail()));

        Page<Tag> tagPage = tagRepository.findAll(filter, pageable);

        List<TagModel> tagModels = new ArrayList<>();
        if (!tagPage.isEmpty()) {
            for (Tag tag : tagPage.getContent()) {
                tagModels.add(new TagModel(tag));
            }
        }

        return ResponseEntity
                .ok()
                .body(tagModels);
    }

    /**
     * Retrieves a single tag by its ID and the associated user's email.
     *
     * @param id    The ID of the tag.
     * @param email The email of the user.
     * @return A ResponseEntity containing the requested TagModel with status code ok if the tag exists, otherwise status code bad request.
     */
    public ResponseEntity<TagModel> getTag(String email, Long id) {
        User userFromDb = userRepository.findByEmail(email);
        Tag tagFromDb = tagRepository.findByIdAndCreatedBy(id, userFromDb);
        if (tagFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        TagModel tagModel = new TagModel(tagFromDb);
        return ResponseEntity
                .ok()
                .body(tagModel);
    }

    /**
     * Creates a new tag for the specified user.
     *
     * @param email          The email of the user creating the tag.
     * @param tagCreateModel The tag data for creation.
     * @return A ResponseEntity containing the newly created TagModel with status code ok.
     */
    public ResponseEntity<TagModel> createTag(String email, TagCreateModel tagCreateModel) {
        User userFromDb = userRepository.findByEmail(email);
        Tag tagToCreate = new Tag(userFromDb, tagCreateModel.getName());

        Tag createdTag = tagRepository.saveAndFlush(tagToCreate);
        TagModel tagModel = new TagModel(createdTag);
        return ResponseEntity
                .accepted()
                .body(tagModel);
    }

    /**
     * Updates an existing tag for the specified user.
     *
     * @param id               The ID of the tag to update.
     * @param email            The email of the user updating the tag.
     * @param tagModelToUpdate The updated tag data.
     * @return A ResponseEntity containing the updated TagModel with status code ok if the tag exists, otherwise status code bad request.
     */
    public ResponseEntity<TagModel> updateTag(String email, Long id, TagModel tagModelToUpdate) {
        User userFromDb = userRepository.findByEmail(email);
        Tag tagFromDb = tagRepository.findByIdAndCreatedBy(id, userFromDb);
        if (tagFromDb == null || (!Objects.equals(id, tagModelToUpdate.getId()))) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        Tag tag = new Tag(
                tagFromDb.getId(),
                tagFromDb.getCreated(),
                tagFromDb.getUpdated(),
                tagFromDb.getCreatedBy(),
                tagModelToUpdate.getName(),
                tagFromDb.getExerciseList(),
                tagFromDb.getWorkoutList()
        );

        Tag updatedTag = tagRepository.saveAndFlush(tag);
        return ResponseEntity
                .ok()
                .body(new TagModel(updatedTag));
    }

    /**
     * Deletes a tag owned by the specified user.
     *
     * @param id    The ID of the tag to delete.
     * @param email The email of the user deleting the tag.
     * @return A ResponseEntity with status code ok if the tag exists, otherwise status code bad request.
     */
    public ResponseEntity deleteTag(String email, Long id) {
        User userFromDb = userRepository.findByEmail(email);
        Tag tagFromDb = tagRepository.findByIdAndCreatedBy(id, userFromDb);
        if (tagFromDb == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        for (Exercise exercise : tagFromDb.getExerciseList()) {
            exercise.getTags().remove(tagFromDb);
        }
        for (Workout workout : tagFromDb.getWorkoutList()) {
            workout.getTags().remove(tagFromDb);
        }
        exerciseRepository.saveAllAndFlush(tagFromDb.getExerciseList());
        workoutRepository.saveAllAndFlush(tagFromDb.getWorkoutList());

        tagRepository.delete(tagFromDb);
        return ResponseEntity
                .ok()
                .build();
    }
}
