package de.fherfurt.bravofit.storage.services.helper;

import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import org.springframework.data.domain.Sort;

import java.util.Objects;

/**
 * A utility class for creating sorting configurations.
 *
 * @author @ja6235fl
 */
public class SortHelper {
    /**
     * Creates a Sort object based on the specified sorting field and order.
     *
     * @param sortBy    The field to sort by.
     * @param sortOrder The sorting order (ASC for ascending, DESC for descending).
     * @return A Sort object configured for the specified sorting field and order.
     */
    public static Sort createSort(String sortBy, SortOrder sortOrder) {
        if (Objects.equals(sortOrder, SortOrder.ASC)) {
            return Sort.by(Sort.Order.asc(sortBy));
        } else {
            return Sort.by(Sort.Order.desc(sortBy));
        }
    }
}
