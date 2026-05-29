package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The `TagModel` class represents a model that encapsulates information from a `Tag`
 * entity for presentation purposes
 *
 * @author @em4167al
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TagModel {
    @NotNull
    @Positive
    private Long id;
    @NotBlank
    @Size(max = 30, message = "Invalid name, maximum size is 30")
    private String name;

    public TagModel(Tag tag) {
        this.id = tag.getId();
        this.name = tag.getName();
    }
}
