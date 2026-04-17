package com.volunteer.match.repository;

import com.volunteer.match.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByProjectId(Long projectId);
    List<Application> findByVolunteerId(Long volunteerId);
}
