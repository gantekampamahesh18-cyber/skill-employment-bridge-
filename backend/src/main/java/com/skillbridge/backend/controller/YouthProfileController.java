package com.skillbridge.backend.controller;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.skillbridge.backend.model.YouthProfile;
import com.skillbridge.backend.repository.YouthProfileRepository;

import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/youth")
public class YouthProfileController {

    private final YouthProfileRepository repository;

    public YouthProfileController(YouthProfileRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public YouthProfile registerYouth(
            @Valid @RequestBody YouthProfile youthProfile) {
        try {
            return repository.save(youthProfile);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "This email address may already be registered."
            );
        }
    }

    @GetMapping
    public List<YouthProfile> getAllYouth() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public YouthProfile getYouthById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Youth profile not found"
                ));
    }
    @PutMapping("/{id}")
    public YouthProfile updateYouth(
            @PathVariable Long id,
            @Valid @RequestBody YouthProfile updatedProfile) {

        YouthProfile existingProfile = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Youth profile not found"
                ));

        existingProfile.setFullName(updatedProfile.getFullName());
        existingProfile.setAge(updatedProfile.getAge());
        existingProfile.setEducation(updatedProfile.getEducation());
        existingProfile.setLocation(updatedProfile.getLocation());
        existingProfile.setEmail(updatedProfile.getEmail());

        existingProfile.setFieldOfStudy(updatedProfile.getFieldOfStudy());
        existingProfile.setInstitution(updatedProfile.getInstitution());
        existingProfile.setGraduationYear(updatedProfile.getGraduationYear());
        existingProfile.setExperienceLevel(updatedProfile.getExperienceLevel());
        existingProfile.setPreferredJobRole(updatedProfile.getPreferredJobRole());
        existingProfile.setEmploymentStatus(updatedProfile.getEmploymentStatus());

        return repository.save(existingProfile);
    }
   
    @DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
@Transactional
public void deleteYouth(@PathVariable Long id) {

    YouthProfile youth = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Youth profile not found"
            ));

    youth.getSkills().clear();
    repository.saveAndFlush(youth);
    repository.delete(youth);
}
}