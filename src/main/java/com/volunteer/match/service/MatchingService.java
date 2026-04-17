package com.volunteer.match.service;

import com.volunteer.match.entity.Project;
import com.volunteer.match.entity.User;
import com.volunteer.match.repository.ProjectRepository;
import com.volunteer.match.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    public List<Project> findMatchingProjectsForUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || user.getSkills() == null) {
            return List.of();
        }
        String[] userSkills = user.getSkills().split(",");
        return projectRepository.findAll().stream()
                .filter(project -> project.getRequiredSkills() != null &&
                        containsAnySkill(userSkills, project.getRequiredSkills().split(",")))
                .collect(Collectors.toList());
    }

    private boolean containsAnySkill(String[] userSkills, String[] requiredSkills) {
        for (String userSkill : userSkills) {
            for (String requiredSkill : requiredSkills) {
                if (userSkill.trim().equalsIgnoreCase(requiredSkill.trim())) {
                    return true;
                }
            }
        }
        return false;
    }
}
