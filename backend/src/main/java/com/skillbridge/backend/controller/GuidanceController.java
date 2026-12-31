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

    private YouthProfile profile(HttpServletRequest request) {
        Account account=(Account)request.getAttribute("account");
        if (!"YOUTH".equals(account.role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return account.profileId==null?null:em.find(YouthProfile.class,account.profileId);
    }
    private List<String> skills(YouthProfile profile) {
        return profile==null?List.of():profile.getSkills().stream().map(Skill::getName).filter(Objects::nonNull).toList();
    }
    public record RouteMatch(OpportunityCatalog.Route route, Long matchPercentage,
                             List<String> matchedSkills, List<String> missingSkills) {}
    private RouteMatch compare(OpportunityCatalog.Route route,List<String> have,boolean hasProfile) {
        List<String> matched=route.skills().stream().filter(s->have.stream().anyMatch(s::equalsIgnoreCase)).toList();
        List<String> missing=route.skills().stream().filter(s->!matched.contains(s)).toList();
        Long percentage=hasProfile?Math.round(100.0*matched.size()/route.skills().size()):null;
        return new RouteMatch(route,percentage,matched,missing);
    }
    @GetMapping("/opportunities/recommendations")
    public List<RouteMatch> recommendations(HttpServletRequest request) {
        YouthProfile profile=profile(request);
        List<String> have=skills(profile);
        return OpportunityCatalog.ROUTES.stream().map(r->compare(r,have,profile!=null))
            .sorted(Comparator.comparing(RouteMatch::matchPercentage,Comparator.nullsLast(Comparator.reverseOrder())))
            .toList();
    }
    public record Gap(String jobTitle,Long matchPercentage,List<String> requiredSkills,
                      List<String> matchedSkills,List<String> missingSkills) {}
    @GetMapping("/opportunities/{id}/skill-gap")
    public Gap skillGap(HttpServletRequest request,@PathVariable String id) {
        YouthProfile profile=profile(request);
        if (profile==null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Create your profile before analyzing skills.");
        var route=OpportunityCatalog.ROUTES.stream().filter(r->r.id().equals(id)).findFirst()
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        RouteMatch match=compare(route,skills(profile),true);
        return new Gap(route.title(),match.matchPercentage(),route.skills(),match.matchedSkills(),match.missingSkills());
    }

    public record Question(String message) {}
    @PostMapping("/assistant")
    public OpportunityAssistant.Reply ask(HttpServletRequest request,@RequestBody Question input) {
        if (input.message()==null || input.message().isBlank() || input.message().length()>1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a question of up to 1000 characters.");
        Account account=(Account)request.getAttribute("account");
        YouthProfile profile=account.profileId==null?null:em.find(YouthProfile.class,account.profileId);
        return OpportunityAssistant.reply(input.message(),skills(profile),profile!=null);
    }
}
