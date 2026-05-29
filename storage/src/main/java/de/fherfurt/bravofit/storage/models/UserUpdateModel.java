package de.fherfurt.bravofit.storage.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The `UserUpdateModel` class represents a model that encapsulates information for the update of a `User`
 * entity
 *
 * @author @em4167al
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateModel {
    @Email
    @Size(max = 50, message = "Invalid email, maximum size is 50")
    private String email;
    private String password;
}
