package com.skillbridge.backend.config;

import com.skillbridge.backend.model.*;
import java.util.*;

/** Content-based recommendation using TF-IDF weighted cosine similarity. */
public final class CareerRecommender {
    private CareerRecommender() {}
    private static Set<String> features(Collection<String> skills, String title) {
        Set<String> features=new HashSet<>();
        for (String skill:skills) features.add("skill:"+skill.trim().toLowerCase(Locale.ROOT));
        if (title!=null) for (String word:title.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
            if (word.length()>2) features.add("title:"+word);
        return features;
    }
    public static Map<Long,Double> score(YouthProfile profile,List<Job> jobs) {
        List<Set<String>> documents=new ArrayList<>();
        Map<String,Integer> frequency=new HashMap<>();
        for (Job job:jobs) {
            Set<String> doc=features(job.getRequiredSkills().stream().map(Skill::getName).filter(Objects::nonNull).toList(),job.getTitle());
            documents.add(doc);
            for (String f:doc) frequency.merge(f,1,Integer::sum);
        }
        Set<String> query=features(profile.getSkills().stream().map(Skill::getName).filter(Objects::nonNull).toList(),profile.getPreferredJobRole());
        Map<Long,Double> scores=new HashMap<>();
        for (int i=0;i<jobs.size();i++) {
            Set<String> doc=documents.get(i);
            Set<String> union=new HashSet<>(query); union.addAll(doc);
            double dot=0, qnorm=0, dnorm=0;
            for (String f:union) {
                double weight=1+Math.log((1.0+jobs.size())/(1+frequency.getOrDefault(f,0)));
                double q=query.contains(f)?weight:0, d=doc.contains(f)?weight:0;
                dot+=q*d; qnorm+=q*q; dnorm+=d*d;
            }
            scores.put(jobs.get(i).getId(),qnorm==0 || dnorm==0?0:dot/Math.sqrt(qnorm*dnorm));
        }
        return scores;
    }
}
