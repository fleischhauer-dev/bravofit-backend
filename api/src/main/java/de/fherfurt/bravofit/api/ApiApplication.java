package de.fherfurt.bravofit.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Entrypoint for Spring Boot Application
 */
@SpringBootApplication
@ComponentScan(basePackages = "de.fherfurt.bravofit")
@EntityScan(basePackages = "de.fherfurt.bravofit.storage.entities")
@EnableJpaRepositories(basePackages = "de.fherfurt.bravofit.storage.repositories")
@OpenAPIDefinition(
        info = @Info(
                title = "Bravofit",
                description = "A simple workout buddy application."),
        tags = {
                @Tag(name = "Exercises", description = "Manage your exercises"),
                @Tag(name = "Metrics", description = "Manage your exercise metrics"),
                @Tag(name = "Tags", description = "Manage your tags"),
                @Tag(name = "Tracked", description = "Manage your workout sessions"),
                @Tag(name = "Users", description = "Manage your account"),
                @Tag(name = "Workouts", description = "Manage your workouts"),
                @Tag(name = "Tracker", description = "Manage your workout schedule")
        })
@SecurityScheme(
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
)
public class ApiApplication {
    /**
     * starts Spring Boot Application
     *
     * @param args
     */
    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
