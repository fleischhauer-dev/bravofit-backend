package de.fherfurt.bravofit.storage.services.helper;

import de.fherfurt.bravofit.storage.entities.Tag;
import de.fherfurt.bravofit.storage.entities.User;
import de.fherfurt.bravofit.storage.models.TagModel;
import de.fherfurt.bravofit.storage.repositories.TagRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper class with Tag related method(s) for multiple services
 *
 * @author @em4167al
 */
@Component
public class TagServiceHelper {
    private final TagRepository tagRepository;

    public TagServiceHelper(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    /**
     * Creates a list of Tag objects from the provided TagModel list, filtering by the user.
     *
     * @param user      The user associated with the tags.
     * @param tagModels The list of TagModel objects to create tags from.
     * @return A list of Tag objects if the tags existed before, else null
     */
    public List<Tag> createTagListFromModel(User user, List<TagModel> tagModels) {
        List<Tag> tags = new ArrayList<>();
        for (TagModel tag : tagModels) {
            Tag tagFromDb = tagRepository.findByIdAndCreatedBy(tag.getId(), user);
            if (tagFromDb != null) {
                tags.add(tagFromDb);
            } else {
                return null;
            }
        }
        return tags;
    }
}
