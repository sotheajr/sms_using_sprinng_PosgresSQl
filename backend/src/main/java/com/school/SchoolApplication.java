package com.school;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * ថ្នាក់គោលសម្រាប់ដំណើរការប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
 * គាំទ្រ Java 21 និង Spring Boot 3.x
 */
@SpringBootApplication
public class SchoolApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchoolApplication.class, args);
    }
}
