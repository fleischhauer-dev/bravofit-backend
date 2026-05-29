package de.fherfurt.bravofit.storage.services.helper.filterWrapper;

import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * A data class representing default filtering parameters for querying entities
 *
 * @author @ja6235fl
 */
@Getter
@AllArgsConstructor
public class DefaultFilterParams {
    private String email;
    private int pageNumber;
    private int pageSize;
    private String sortBy;
    private SortOrder sortOder;
    private DateFilter dateFilter;
    private long date;
}
