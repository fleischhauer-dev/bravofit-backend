package de.fherfurt.bravofit.api.controller;

import de.fherfurt.bravofit.storage.models.UserCreateModel;
import de.fherfurt.bravofit.storage.models.UserModel;
import de.fherfurt.bravofit.storage.models.UserUpdateModel;
import de.fherfurt.bravofit.storage.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

/**
 * REST-controller class for /users endpoint and authentication
 *
 * @author @em4167al
 */
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Creates a new user by signing up.
     *
     * @param userCreateUpdateModel The user data for creation.
     * @return A ResponseEntity containing the created UserModel.
     */
    @Operation(summary = "Creates a new user account",
            tags = {"Users"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Successfully created the user",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PostMapping("/signup")
    private ResponseEntity<UserModel> createUser(
            @RequestBody @Valid UserCreateModel userCreateUpdateModel
    ) {
        return userService.createUser(userCreateUpdateModel);
    }

    /**
     * Handles user login.
     *
     * @param userToLogin The user data for login.
     * @return A ResponseEntity containing the logged in UserModel.
     */
    @Operation(summary = "Login a user",
            tags = {"Users"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserModel.class))}),
            @ApiResponse(responseCode = "400", description = "Bad Request: Invalid input")
    })
    @PostMapping("/login")
    private ResponseEntity<UserModel> loginUser(
            @RequestBody @Valid UserCreateModel userToLogin
    ) {
        return userService.loginUser(userToLogin);
    }

    /**
     * Retrieves user data.
     *
     * @param user The authenticated user.
     * @return A ResponseEntity containing the UserModel for the authenticated user.
     */
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found the user",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserModel.class))})
    })
    @Operation(security = @SecurityRequirement(name = "basicAuth"),
            summary = "Retrieves details of the authenticated user",
            tags = {"Users"}
    )
    @GetMapping
    private ResponseEntity<UserModel> getUser(
            @AuthenticationPrincipal User user
    ) {
        return userService.getUser(user.getUsername());
    }

    /**
     * Updates user data.
     *
     * @param user              The authenticated user.
     * @param userModelToUpdate The updated user data.
     * @return A ResponseEntity containing the updated UserModel.
     */
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated the user",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserModel.class))})
    })
    @Operation(security = @SecurityRequirement(name = "basicAuth"),
            summary = "Updates the details of the authenticated user's account",
            tags = {"Users"}
    )
    @PutMapping
    private ResponseEntity<UserModel> updateUser(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid UserUpdateModel userModelToUpdate
    ) {
        return userService.updateUser(user.getUsername(), userModelToUpdate);
    }

    /**
     * Deletes a user.
     *
     * @param user The authenticated user.
     * @return A ResponseEntity with status code ok.
     */
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted the user")
    })
    @Operation(security = @SecurityRequirement(name = "basicAuth"),
            summary = "Deletes the account of the authenticated user",
            tags = {"Users"}
    )
    @DeleteMapping
    private ResponseEntity deleteUser(
            @AuthenticationPrincipal User user
    ) {
        return userService.deleteUser(user.getUsername());
    }
}
