package com.skillbridge.backend.controller;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.skillbridge.backend.model.Skill;
import com.skillbridge.backend.model.YouthProfile;
import com.skillbridge.backend.repository.SkillRepository;
import com.skillbridge.backend.repository.YouthProfileRepository;

@RestController
@RequestMapping("/api/youth")
public class YouthSkillController {

    private final YouthProfileRepository youthRepository;
    private final SkillRepository skillRepository;

    public YouthSkillController(
            YouthProfileRepository youthRepository,
            SkillRepository skillRepository) {
        this.youthRepository = youthRepository;
        this.skillRepository = skillRepository;
    }

    @PutMapping("/{youthId}/skills/{skillId}")
    public Set<Skill> addSkill(
            @PathVariable Long youthId,
            @PathVariable Long skillId) {

        YouthProfile youth = youthRepository.findById(youthId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Youth profile not found"));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Skill not found"));

        youth.getSkills().add(skill);
        youthRepository.save(youth);

        return youth.getSkills();
    }

    @GetMapping("/{youthId}/skills")
    public Set<Skill> getYouthSkills(@PathVariable Long youthId) {
        YouthProfile youth = youthRepository.findById(youthId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Youth profile not found"));

        return youth.getSkills();
 
    }
    @DeleteMapping("/{youthId}/skills/{skillId}")
    public Set<Skill> removeSkill(
            @PathVariable Long youthId,
            @PathVariable Long skillId) {

        YouthProfile youth = youthRepository.findById(youthId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Youth profile not found"));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Skill not found"));

        youth.getSkills().remove(skill);
        youthRepository.save(youth);

        return youth.getSkills();
    }
}
