package com.volunteer.match.controller;

import com.volunteer.match.entity.Application;
import com.volunteer.match.entity.Notification;
import com.volunteer.match.entity.Project;
import com.volunteer.match.entity.User;
import com.volunteer.match.repository.ApplicationRepository;
import com.volunteer.match.repository.NotificationRepository;
import com.volunteer.match.repository.ProjectRepository;
import com.volunteer.match.repository.UserRepository;
import com.volunteer.match.service.MatchingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:8082"})
public class VolunteerController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private MatchingService matchingService;

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/users")
    public User createUser(@RequestBody User user) {
        return userRepository.save(user);
    }

    @PutMapping("/users/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User userUpdate) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            if (userUpdate.getName() != null) {
                user.setName(userUpdate.getName());
            }
            if (userUpdate.getSkills() != null) {
                user.setSkills(userUpdate.getSkills());
            }
            return userRepository.save(user);
        }
        return null;
    }

    @GetMapping("/users/{userId}/notifications")
    public List<Notification> getUserNotifications(@PathVariable Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/notifications/{notificationId}/read")
    public Notification markNotificationRead(@PathVariable Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            Notification note = notification.get();
            note.setIsRead(true);
            return notificationRepository.save(note);
        }
        return null;
    }

    @PostMapping("/login")
    public User login(@RequestBody User loginUser) {
        Optional<User> user = userRepository.findAll().stream()
                .filter(u -> u.getEmail().equals(loginUser.getEmail()) && u.getPassword().equals(loginUser.getPassword()))
                .findFirst();
        return user.orElse(null);
    }

    @GetMapping("/projects")
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @GetMapping("/ngo/{ngoId}/projects")
    public List<Project> getProjectsByNTOwner(@PathVariable Long ngoId) {
        return projectRepository.findByOwnerId(ngoId);
    }

    @PutMapping("/projects/{projectId}")
    public Project updateProject(@PathVariable Long projectId, @RequestParam Long userId, @RequestBody Project projectUpdate) {
        Optional<Project> existingProject = projectRepository.findById(projectId);
        Optional<User> user = userRepository.findById(userId);

        if (existingProject.isPresent() && user.isPresent() && "NGO".equals(user.get().getRole())) {
            Project project = existingProject.get();
            if (!project.getOwnerId().equals(userId)) {
                return null;
            }
            if (projectUpdate.getName() != null) {
                project.setName(projectUpdate.getName());
            }
            if (projectUpdate.getDescription() != null) {
                project.setDescription(projectUpdate.getDescription());
            }
            if (projectUpdate.getRequiredSkills() != null) {
                project.setRequiredSkills(projectUpdate.getRequiredSkills());
            }
            return projectRepository.save(project);
        }
        return null;
    }

    @PostMapping("/projects")
    public Project createProject(@RequestBody Project project, @RequestParam Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent() && "NGO".equals(user.get().getRole())) {
            project.setOwnerId(userId);
            return projectRepository.save(project);
        }
        return null;
    }

    @PostMapping("/projects/{projectId}/apply")
    public Application applyToProject(@PathVariable Long projectId, @RequestParam Long userId) {
        Optional<User> volunteer = userRepository.findById(userId);
        Optional<Project> project = projectRepository.findById(projectId);

        if (volunteer.isPresent() && project.isPresent() && "VOLUNTEER".equals(volunteer.get().getRole())) {
            boolean alreadyApplied = applicationRepository.findByVolunteerId(userId).stream()
                    .anyMatch(a -> a.getProjectId().equals(projectId));
            if (alreadyApplied) {
                return null;
            }
            Application application = new Application(projectId, userId);
            Application savedApplication = applicationRepository.save(application);

            notificationRepository.save(new Notification(
                    project.get().getOwnerId(),
                    "New volunteer application from " + volunteer.get().getName() + " for project '" + project.get().getName() + "'."
            ));

            return savedApplication;
        }
        return null;
    }

    @GetMapping("/projects/{projectId}/applications")
    public List<Application> getProjectApplications(@PathVariable Long projectId, @RequestParam Long userId) {
        Optional<Project> project = projectRepository.findById(projectId);
        Optional<User> user = userRepository.findById(userId);
        if (project.isPresent() && user.isPresent() && "NGO".equals(user.get().getRole()) && project.get().getOwnerId().equals(userId)) {
            return applicationRepository.findByProjectId(projectId);
        }
        return List.of();
    }

    @GetMapping("/users/{userId}/applications")
    public List<Application> getVolunteerApplications(@PathVariable Long userId) {
        return applicationRepository.findByVolunteerId(userId);
    }

    @PutMapping("/applications/{applicationId}")
    public Application updateApplicationStatus(@PathVariable Long applicationId, @RequestParam Long userId, @RequestBody Application update) {
        Optional<Application> application = applicationRepository.findById(applicationId);
        if (application.isEmpty()) {
            return null;
        }

        Application existingApplication = application.get();
        Optional<Project> project = projectRepository.findById(existingApplication.getProjectId());
        Optional<User> ngo = userRepository.findById(userId);

        if (project.isPresent() && ngo.isPresent() && "NGO".equals(ngo.get().getRole()) && project.get().getOwnerId().equals(userId)) {
            if (update.getStatus() != null && ("APPROVED".equals(update.getStatus()) || "REJECTED".equals(update.getStatus()))) {
                existingApplication.setStatus(update.getStatus());
                Application saved = applicationRepository.save(existingApplication);
                Optional<User> volunteer = userRepository.findById(existingApplication.getVolunteerId());
                if (volunteer.isPresent()) {
                    String message = "Your application for project '" + project.get().getName() + "' was " + update.getStatus().toLowerCase() + ".";
                    notificationRepository.save(new Notification(volunteer.get().getId(), message));
                }
                return saved;
            }
        }

        return null;
    }

    @GetMapping("/users/{userId}/matches")
    public List<Project> getMatchesForUser(@PathVariable Long userId) {
        return matchingService.findMatchingProjectsForUser(userId);
    }
}
