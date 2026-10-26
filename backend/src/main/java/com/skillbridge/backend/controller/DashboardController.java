package com.skillbridge.backend.controller;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillbridge.backend.repository.JobRepository;
import com.skillbridge.backend.repository.YouthProfileRepository;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final YouthProfileRepository youthRepository;
    private final JobRepository jobRepository;

    public DashboardController(
            YouthProfileRepository youthRepository,
            JobRepository jobRepository) {
        this.youthRepository = youthRepository;
        this.jobRepository = jobRepository;
    }

    @GetMapping("/stats")
    public Map<String, Long> getStats() {
        Map<String, Long> stats = new LinkedHashMap<>();

        stats.put("registeredYouth", youthRepository.count());
        stats.put("availableJobs", jobRepository.count());
        stats.put("trainingCourses", 0L);
        stats.put("successfulMatches", 0L);

        return stats;
    }
}
