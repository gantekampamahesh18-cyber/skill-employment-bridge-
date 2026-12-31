package com.skillbridge.backend.config;

import java.util.*;
import java.util.stream.Collectors;
import static com.skillbridge.backend.config.OpportunityCatalog.Route;

/** Local TF-IDF retrieval over the curated catalogue. No external data transfer. */
public final class OpportunityAssistant {
    private OpportunityAssistant() {}
    private static final Set<String> STOP=Set.of("the","and","for","with","that","this","what","which","how","can","you","your","my","to","a","an","in","is","of","me","i","please","want","show","jobs","job","roles","role","career","careers");
    private static final Map<String,String> ALIASES=Map.ofEntries(
        Map.entry("railways","railway"),Map.entry("railroads","railway"),Map.entry("rrb","railway"),
        Map.entry("group1","group"),Map.entry("group-i","group"),Map.entry("appsc","state"),Map.entry("tnpsc","state"),
        Map.entry("tgpsc","state"),Map.entry("tspsc","state"),Map.entry("electronics","ece"),
        Map.entry("electrical","eee"),Map.entry("mech","mechanical"),Map.entry("govt","government"),
        Map.entry("government","government"),Map.entry("sarkari","government"),Map.entry("exams","exam"),
        Map.entry("examination","exam"),Map.entry("examinations","exam"),Map.entry("chips","vlsi"));
    private static Set<String> tokens(String text) {
        Set<String> result=new HashSet<>();
        for (String word:Objects.toString(text,"").toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (word.isBlank() || STOP.contains(word)) continue;
            result.add(ALIASES.getOrDefault(word,word));
        }
        return result;
    }
    private static Set<String> document(Route r) {
        return tokens(r.title()+" "+r.branch()+" "+r.category()+" "+r.description()+" "+String.join(" ",r.skills()));
    }
    public record Reply(String answer,List<Route> suggestions,String method) {}
    public static Reply reply(String question,List<String> skills,boolean hasProfile) {
        Set<String> query=tokens(question);
        Set<String> profile=tokens(String.join(" ",skills));
        List<Route> routes=OpportunityCatalog.ROUTES;
        Map<String,Integer> frequencies=new HashMap<>();
        for (Route r:routes) for (String t:document(r)) frequencies.merge(t,1,Integer::sum);
        boolean personal=query.isEmpty() || query.contains("skills") || query.contains("match") || query.contains("recommend") || query.contains("profile");
        boolean government=query.contains("government") || query.contains("group") || query.contains("railway") || query.contains("ssc") || query.contains("upsc");
        if (query.contains("group")) query.add("state");
        if (government && query.size()<=2) query.add("government");
        Map<Route,Double> scores=new LinkedHashMap<>();
        for (Route r:routes) {
            Set<String> doc=document(r); double score=0;
            for (String t:query) if (doc.contains(t)) score+=1+Math.log((1.0+routes.size())/(1+frequencies.getOrDefault(t,0)));
            if (personal) for (String t:profile) if (doc.contains(t)) score+=0.35;
            if (government && !r.category().equals("Government")) score=0;
            scores.put(r,score);
        }
        List<Route> suggestions=scores.entrySet().stream().filter(e->e.getValue()>0)
            .sorted(Map.Entry.<Route,Double>comparingByValue().reversed()).limit(3).map(Map.Entry::getKey).toList();
        String q=question.toLowerCase(Locale.ROOT);
        String answer;
        if (q.contains("resume") || q.contains("cv ")) {
            answer="Use Resume builder to describe projects, tools and measurable results. Tailor your summary to the role and include only skills you can demonstrate.";
        } else if (q.contains("skill gap") || q.contains("missing skill")) {
            answer=hasProfile?"Open Skill gap analysis and select a posted job to compare its requirements with your saved skills. Use Training to plan practice.":"Create your profile with your skills, then open Skill gap analysis and select a posted job.";
        } else if (suggestions.isEmpty()) {
            answer="I can help explore ECE, Mechanical, EEE and government routes or explain skill gaps and resumes. Try asking about a branch or exam, such as RRB or Group I.";
        } else {
            answer="These catalogue routes may fit your question. "+(government?"Check the official notification for eligibility and application dates.":"Compare the listed skills with your profile and explore the linked career portal.");
            if (personal && !hasProfile) answer+=" Create a profile for suggestions based on your saved skills.";
        }
        if (q.contains("resume") || q.contains("skill gap") || q.contains("missing skill")) suggestions=List.of();
        return new Reply(answer,suggestions,"Local TF-IDF catalogue retrieval");
    }
}
