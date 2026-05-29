package de.fherfurt.bravofit.storage;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "de.fherfurt.bravofit.storage.entities")
@ComponentScan(basePackages = "de.fherfurt.bravofit")
@EnableJpaRepositories(basePackages = "de.fherfurt.bravofit.storage.repositories")
public class TestApplication {
}