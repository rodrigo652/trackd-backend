package com.rodrigo.trackd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.rodrigo.trackd",
        "controller",
        "service",
        "config",
        "security",
        "integration",
        "exception"
})
@EntityScan(basePackages = "model")
@EnableJpaRepositories(basePackages = "repository")
public class TrackdApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrackdApplication.class, args);
    }

}
