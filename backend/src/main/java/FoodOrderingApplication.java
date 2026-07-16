package com.savoria.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
@ComponentScan("com.savoria.food")
@EntityScan("com.savoria.food.entity")
@EnableJpaRepositories("com.savoria.food.repository")
public class FoodOrderingApplication {

    private static final Logger log = LoggerFactory.getLogger(FoodOrderingApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(FoodOrderingApplication.class, args);
        log.info("==============================================");
        log.info("  Savoria Food Ordering API started on :8080 ");
        log.info("==============================================");
    }
}