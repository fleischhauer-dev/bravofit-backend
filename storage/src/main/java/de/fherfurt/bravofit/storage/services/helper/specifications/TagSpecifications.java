package de.fherfurt.bravofit.storage.services.helper.specifications;

import de.fherfurt.bravofit.storage.entities.Tag;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

/**
 * A utility class that provides Specifications for querying tags based on various criteria
 *
 * @author @em4167al
 */
public class TagSpecifications {
    /**
     * Creates a Specification for filtering tags based on the provided tag name.
     *
     * @param name The tag name to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided tag name is empty, returns null (no filtering by tag).
     * Otherwise, returns a Specification that filters tags by matching the "name" attribute of the Tag entity with the provided tag name.
     */
    public static Specification<Tag> withName(String name) {
        if (Objects.equals(name, "")) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(root.get("name"), "%" + name + "%");
    }
}
