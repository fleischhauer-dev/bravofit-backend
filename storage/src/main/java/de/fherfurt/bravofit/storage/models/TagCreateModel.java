package de.fherfurt.bravofit.storage.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The `TagCreateModel` class represents a model that encapsulates information for the creation of a new `Tag`
 * entity
 *
 * @author @em4167al
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TagCreateModel {
    @NotBlank
    @Size(max = 30, message = "Invalid name, maximum size is 30")
    private String name;
}
