package de.fherfurt.bravofit.api.controller;

import de.fherfurt.bravofit.storage.models.TagCreateModel;
import de.fherfurt.bravofit.storage.models.TagModel;
import de.fherfurt.bravofit.storage.services.TagService;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.DateFilter;
import de.fherfurt.bravofit.storage.services.helper.filterEnums.SortOrder;
import de.fherfurt.bravofit.storage.services.helper.filterWrapper.DefaultFilterParams;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-controller class for /tags endpoint
 *
 * @author @em4167al
 */
@RestController
@RequestMapping("/tags")
@SecurityRequirements(
        @SecurityRequirement(name = "basicAuth")
)
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    /**
     * Retrieves a list of tags based on filtering and pagination parameters.
     *
     * @param user       The authenticated user.
     * @param pageNumber The page number for pagination.
     * @param pageSize   The number of items per page.
     * @param sortBy     The field to sort the results by.
     * @param sortOrder  The sorting order, either ASC or DESC.
     * @param dateFilter The filter for tag creation dates.
     * @param date       The specific date for filtering tags.
     * @param name       The filter for tag name.
     * @return A ResponseEntity containing a list of TagModels that match the criteria.
     */
    @Operation(summary = "Retrieves a list of tags based on filtering criteria",
            tags = {"Tags"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found all tags",
                    content = {@Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = TagModel.class)))})
    })
    @GetMapping
    private ResponseEntity<List<TagModel>> getAllTags(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "5") int pageSize,
            @RequestParam(defaultValue = "created") String sortBy,
            @RequestParam(defaultValue = "DESC") SortOrder sortOrder,
            @RequestParam(defaultValue = "PRE") DateFilter dateFilter,
            @RequestParam(defaultValue = "0") long date,
            @RequestParam(defaultValue = "") String name
    ) {
        DefaultFilterParams defaultFilterParams = new DefaultFilterParams(user.getUsername(), pageNumber, pageSize, sortBy, sortOrder, dateFilter, date
        );
        return tagService.getAllTags(name, defaultFilterParams);
    }

    /**
     * Retrieves a specific tag by its ID.
     *
     * @param id   The ID of the tag to retrieve.
     * @param user The authenticated user.
     * @return A ResponseEntity containing the TagModel if found.
     */
    @Operation(summary = "Retrieves details of a specific tag by its ID",
            tags = {"Tags"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found a tag by ID",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = TagModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @GetMapping("/{id}")
    private ResponseEntity<TagModel> getTag(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return tagService.getTag(user.getUsername(), id);
    }

    /**
     * Creates a new tag.
     *
     * @param user           The authenticated user.
     * @param tagCreateModel The tag data for creation.
     * @return A ResponseEntity containing the created TagModel.
     */
    @Operation(summary = "Create a new tag",
            tags = {"Tags"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Successfully created the tag",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = TagModel.class))})
    })
    @PostMapping
    private ResponseEntity<TagModel> createTag(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid TagCreateModel tagCreateModel
    ) {
        return tagService.createTag(user.getUsername(), tagCreateModel);
    }

    /**
     * Updates an existing tag.
     *
     * @param id               The ID of the tag to update.
     * @param user             The authenticated user.
     * @param tagModelToUpdate The updated tag data.
     * @return A ResponseEntity containing the updated TagModel.
     */
    @Operation(summary = "Updates an existing tag by its ID",
            tags = {"Tags"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated the tag",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = TagModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PutMapping("/{id}")
    private ResponseEntity<TagModel> updateTag(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid TagModel tagModelToUpdate
    ) {
        return tagService.updateTag(user.getUsername(), id, tagModelToUpdate);
    }

    /**
     * Deletes a tag.
     *
     * @param id   The ID of the tag to delete.
     * @param user The authenticated user.
     * @return A ResponseEntity indicating the success of the deletion operation.
     */
    @Operation(summary = "Delete a tag by ID",
            tags = {"Tags"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted the tag"),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @DeleteMapping("/{id}")
    private ResponseEntity deleteTag(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return tagService.deleteTag(user.getUsername(), id);
    }
}
