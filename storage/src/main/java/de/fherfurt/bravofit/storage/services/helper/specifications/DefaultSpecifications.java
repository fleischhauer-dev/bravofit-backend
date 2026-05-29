package de.fherfurt.bravofit.storage.services.helper.specifications;

import de.fherfurt.bravofit.storage.entities.Tag;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

/**
 * This class provides utility methods for creating Specifications to filter entities based on various criteria
 *
 * @author @ja6235fl
 */
public class DefaultSpecifications {
    /**
     * Creates a Specification for filtering entities based on a date filter and a reference date.
     *
     * @param dateFilter The date filter to apply (DateFilter.PRE for filtering entities created before the reference date, DateFilter.POST for after).
     * @param date       The reference date to filter by.
     * @param <T>        The type of entity to filter.
     * @return A Specification object representing the filtering condition.
     * If the provided date is 0, returns null (no date-based filtering).
     * Otherwise, returns a Specification that filters based on the provided date filter and reference date.
     */
    public static <T> Specification<T> withDateFilter(DateFilter dateFilter, long date) {
        if (date == 0) {
            return null;
        }
        return (root, query, criteriaBuilder) -> {
            Path<Long> startTimePath = root.get("created");

            if (Objects.requireNonNull(dateFilter) == DateFilter.PRE) {
                return criteriaBuilder.lessThan(startTimePath, date);
            }
            return criteriaBuilder.greaterThan(startTimePath, date);
        };
    }

    /**
     * Creates a Specification for filtering entities by the email of their creator.
     *
     * @param email The email to filter by.
     * @param <T>   The type of entity to filter.
     * @return A Specification object representing the filtering condition.
     * Returns a Specification that filters by matching the "email" attribute of the "createdBy" attribute with the provided email.
     */
    public static <T> Specification<T> withCreatedByEmail(String email) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("createdBy").get("email"), email);
    }

    /**
     * Creates a Specification for filtering exercises/ workouts based on the provided tag name.
     *
     * @param tagName The tag name to filter by.
     * @return A Specification object representing the filtering condition.
     * If the provided tag name is empty, returns null (no filtering by tag).
     * Otherwise, returns a Specification that filters by matching the "name" attribute of the Tag entity associated with the entity.
     */
    public static <T> Specification<T> withTag(String tagName) {
        if (tagName.equals("")) {
            return null;
        }
        return (root, query, criteriaBuilder) -> {
            Join<T, Tag> tagJoin = root.join("tags");

            return criteriaBuilder.equal(tagJoin.get("name"), tagName);
        };
    }
}
