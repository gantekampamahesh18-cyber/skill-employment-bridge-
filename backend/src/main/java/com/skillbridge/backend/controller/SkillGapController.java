package com.skillbridge.backend.controller;

import com.skillbridge.backend.model.Job;
import com.skillbridge.backend.model.YouthProfile;
import com.skillbridge.backend.repository.JobRepository;
import com.skillbridge.backend.repository.YouthProfileRepository;
import com.skillbridge.backend.model.Skill;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analysis")
@CrossOrigin(origins = "http://localhost:5173")
public class SkillGapController {

    private final YouthProfileRepository youthProfileRepository;
    private final JobRepository jobRepository;

    public SkillGapController(
            YouthProfileRepository youthProfileRepository,
            JobRepository jobRepository) {
        this.youthProfileRepository = youthProfileRepository;
        this.jobRepository = jobRepository;
    }

    @GetMapping("/youth/{youthId}/jobs/{jobId}")
    public Map<String, Object> analyzeSkillGap(
            @PathVariable Long youthId,
            @PathVariable Long jobId) {

        YouthProfile youth = youthProfileRepository.findById(youthId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Youth profile not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found"));

        Set<String> youthSkills = youth.getSkills().stream()
                .map(Skill::getName)
                .filter(Objects::nonNull)
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        Set<String> requiredSkills = job.getRequiredSkills().stream()
                .map(Skill::getName)
                .filter(Objects::nonNull)
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        for (Skill skill : job.getRequiredSkills()) {
            String name = skill.getName();
            if (name == null) {
                continue;
            }

            if (youthSkills.contains(name.trim().toLowerCase())) {
                matchedSkills.add(name);
            } else {
                missingSkills.add(name);
            }
        }

        double matchPercentage = requiredSkills.isEmpty()
                ? 0.0
                : Math.round(matchedSkills.size() * 10000.0 / requiredSkills.size()) / 100.0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("youthId", youth.getId());
        result.put("youthName", youth.getFullName());
        result.put("jobId", job.getId());
        result.put("jobTitle", job.getTitle());
        result.put("requiredSkillCount", requiredSkills.size());
        result.put("matchedSkillCount", matchedSkills.size());
        result.put("missingSkillCount", missingSkills.size());
        result.put("matchPercentage", matchPercentage);
        result.put("matchedSkills", matchedSkills);
        result.put("missingSkills", missingSkills);

        return result;
    }
}
