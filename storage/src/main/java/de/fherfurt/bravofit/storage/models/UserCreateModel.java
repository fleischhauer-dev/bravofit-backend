package de.fherfurt.bravofit.storage.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The `UserCreateModel` class represents a model that encapsulates information for the creation of a new `User`
 * entity
 *
 * @author @em4167al
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateModel {
    @NotBlank
    @Email
    @Size(max = 50, message = "Invalid email, maximum size is 50")
    private String email;
    @NotBlank
    private String password;
}
