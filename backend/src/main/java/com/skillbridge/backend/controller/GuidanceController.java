package com.skillbridge.backend.controller;

import com.skillbridge.backend.config.*;
import com.skillbridge.backend.model.*;
import jakarta.persistence.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/platform")
@Transactional(readOnly=true)
public class GuidanceController {
    @PersistenceContext private EntityManager em;

    @GetMapping("/opportunities")
    public List<OpportunityCatalog.Route> opportunities() { return OpportunityCatalog.ROUTES; }

    public record Question(String message) {}
    @PostMapping("/assistant")
    public OpportunityAssistant.Reply ask(HttpServletRequest request,@RequestBody Question input) {
        if (input.message()==null || input.message().isBlank() || input.message().length()>1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a question of up to 1000 characters.");
        Account account=(Account)request.getAttribute("account");
        YouthProfile profile=account.profileId==null?null:em.find(YouthProfile.class,account.profileId);
        List<String> skills=profile==null?List.of():profile.getSkills().stream().map(Skill::getName).filter(Objects::nonNull).toList();
        return OpportunityAssistant.reply(input.message(),skills,profile!=null);
    }
}
