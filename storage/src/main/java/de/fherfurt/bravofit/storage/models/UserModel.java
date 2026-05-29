package de.fherfurt.bravofit.storage.models;

import de.fherfurt.bravofit.storage.entities.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The `UserModel` class represents a model that encapsulates information from a `User`
 * entity for presentation purposes
 *
 * @author @em4167al
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserModel {
    @NotNull
    @Positive
    private Long id;
    @NotBlank
    @Email
    private String email;

    public UserModel(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
    }
}
