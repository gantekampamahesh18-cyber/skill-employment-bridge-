package com.skillbridge.backend.controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.skillbridge.backend.model.Skill;
import com.skillbridge.backend.repository.SkillRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillRepository repository;

    public SkillController(SkillRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Skill createSkill(@Valid @RequestBody Skill skill) {
        return repository.save(skill);
    }

    @GetMapping
    public List<Skill> getAllSkills() {
        return repository.findAll();
    }
}
