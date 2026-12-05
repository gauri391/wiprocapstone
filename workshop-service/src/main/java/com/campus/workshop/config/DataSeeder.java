package com.campus.workshop.config;

import com.campus.workshop.entity.Workshop;
import com.campus.workshop.repository.WorkshopRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Adds a few sample workshops the first time the service starts (only if the table is empty). */
@Component
public class DataSeeder implements CommandLineRunner {

    private final WorkshopRepository repository;

    public DataSeeder(WorkshopRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new Workshop("Full Stack with React", "Web Development",
                        "Hands-on workshop on building a React frontend that talks to REST APIs.",
                        "2 days", "Prof. Sharma", new BigDecimal("299.00"), 40),
                new Workshop("Spring Boot Microservices Basics", "Backend",
                        "Build two small Spring Boot services and connect them with REST calls.",
                        "3 days", "Dr. Verma", new BigDecimal("499.00"), 30),
                new Workshop("Resume and Interview Skills", "Career",
                        "Write a strong resume and practice technical and HR interview rounds.",
                        "1 day", "Ms. Iyer", new BigDecimal("0.00"), 60),
                new Workshop("SQL for Beginners", "Database",
                        "Learn queries, joins and basic design with MySQL.",
                        "1 day", "Mr. Khan", new BigDecimal("149.00"), 50),
                new Workshop("Intro to Machine Learning", "AI",
                        "A gentle introduction to ML concepts with small Python examples.",
                        "2 days", "Dr. Rao", new BigDecimal("399.00"), 25)
        ));
    }
}
