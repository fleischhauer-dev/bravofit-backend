package de.fherfurt.bravofit.storage.services.helper;

import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * A utility class for creating pageable objects to facilitate pagination of data.
 *
 * @author @ja6235fl
 */
public class PaginationHelper {
    /**
     * Creates a Pageable object for data pagination with specified parameters.
     *
     * @param pageNumber The page number to retrieve.
     * @param pageSize   The number of items per page.
     * @param sortBy     The field to sort the data by.
     * @param sortOrder  The sorting order.
     * @return A Pageable object configured for pagination and sorting.
     */
    public static Pageable createPageable(int pageNumber, int pageSize, String sortBy, SortOrder sortOrder) {
        Sort sort = SortHelper.createSort(sortBy, sortOrder);
        return PageRequest.of(pageNumber, pageSize, sort);
    }
}

