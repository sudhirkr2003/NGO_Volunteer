package com.volunteer.match;

import com.volunteer.match.entity.Project;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.volunteer.match.repository.ProjectRepository;

@SpringBootApplication
public class VolunteerApplication implements CommandLineRunner {

    @Autowired
    private ProjectRepository projectRepository;

    public static void main(String[] args) {
        SpringApplication.run(VolunteerApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        if (projectRepository.count() == 0) {
            projectRepository.save(new Project(null, null, "Community Garden", "Help build and maintain a community garden", "gardening, planting"));
            projectRepository.save(new Project(null, null, "Animal Shelter", "Volunteer at local animal shelter", "animals, cleaning"));
            projectRepository.save(new Project(null, null, "Tutoring Program", "Tutor underprivileged children", "teaching, math, english"));
        }
    }
}