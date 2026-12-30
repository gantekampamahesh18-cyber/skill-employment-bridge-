package com.skillbridge.backend.controller;

import com.skillbridge.backend.model.*;
import com.skillbridge.backend.config.CareerRecommender;
import jakarta.persistence.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/platform")
@Transactional
public class PlatformController {
    @PersistenceContext private EntityManager em;
    private Account account(HttpServletRequest r, String role) {
        Account a=(Account)r.getAttribute("account");
        if (role!=null && !role.equals(a.role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return a;
    }
    private <T> T get(Class<T> type, Long id) {
        T item=id==null?null:em.find(type,id);
        if (item==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return item;
    }
    private void fail(String message) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,message); }
    private String required(String s,int max) {
        if (s==null || s.isBlank() || s.length()>max) fail("A required field is missing or too long.");
        return s.trim();
    }
    private Map<String,Object> map(Object... pairs) {
        Map<String,Object> m=new LinkedHashMap<>();
        for (int i=0;i<pairs.length;i+=2) m.put((String)pairs[i],pairs[i+1]);
        return m;
    }
    private List<String> names(Set<Skill> skills) {
        return skills.stream().map(Skill::getName).filter(Objects::nonNull).sorted().toList();
    }
    private Set<Skill> resolve(List<String> values) {
        if (values==null) return new HashSet<>();
        if (values.size()>40) fail("Use at most 40 skills.");
        Map<String,Skill> known=new HashMap<>();
        for (Skill s:em.createQuery("select s from Skill s",Skill.class).getResultList())
            known.put(s.getName().toLowerCase(Locale.ROOT),s);
        Set<Skill> result=new HashSet<>();
        for (String value:values) {
            String name=required(value,100), key=name.toLowerCase(Locale.ROOT);
            Skill s=known.get(key);
            if (s==null) {
                s=new Skill(); s.setName(name); s.setCategory("General"); em.persist(s); known.put(key,s);
            }
            result.add(s);
        }
        return result;
    }
    private void notice(Long id,String message) {
        ActivityNotice n=new ActivityNotice(); n.accountId=id; n.message=message; n.createdAt=System.currentTimeMillis(); em.persist(n);
    }
    public record ResumeInput(String summary,String experience,String projects) {}
    @GetMapping("/resume") public Map<String,Object> resume(HttpServletRequest r) {
        Account a=account(r,"YOUTH"); ResumeDraft draft=em.find(ResumeDraft.class,a.id);
        return map("profile",profileView(profile(a)),"summary",draft==null?"":draft.summary,
            "experience",draft==null?"":draft.experience,"projects",draft==null?"":draft.projects);
    }
    @PutMapping("/resume") public void saveResume(HttpServletRequest r,@RequestBody ResumeInput in) {
        Account a=account(r,"YOUTH");
        if (Objects.toString(in.summary(),"").length()>4000 || Objects.toString(in.experience(),"").length()>8000 ||
            Objects.toString(in.projects(),"").length()>8000) fail("Resume text is too long.");
        ResumeDraft draft=em.find(ResumeDraft.class,a.id);
        boolean fresh=draft==null;
        if (fresh) { draft=new ResumeDraft(); draft.accountId=a.id; }
        draft.summary=in.summary(); draft.experience=in.experience(); draft.projects=in.projects();
        if (fresh) em.persist(draft);
    }
    private YouthProfile profile(Account a) { return a.profileId==null?null:get(YouthProfile.class,a.profileId); }
    private Map<String,Object> profileView(YouthProfile p) {
        if (p==null) return null;
        return map("id",p.getId(),"fullName",p.getFullName(),"email",p.getEmail(),"age",p.getAge(),
            "education",p.getEducation(),"location",p.getLocation(),"fieldOfStudy",p.getFieldOfStudy(),
            "institution",p.getInstitution(),"graduationYear",p.getGraduationYear(),"experienceLevel",p.getExperienceLevel(),
            "preferredJobRole",p.getPreferredJobRole(),"employmentStatus",p.getEmploymentStatus(),"skills",names(p.getSkills()));
    }
    public record ProfileInput(String fullName,Integer age,String education,String location,String fieldOfStudy,
        String institution,Integer graduationYear,String experienceLevel,String preferredJobRole,String employmentStatus,List<String> skills) {}
    @GetMapping("/profile") public Map<String,Object> myProfile(HttpServletRequest r) {
        YouthProfile p=profile(account(r,"YOUTH"));
        return p==null?new LinkedHashMap<>():profileView(p);
    }
    @PutMapping("/profile") public Map<String,Object> saveProfile(HttpServletRequest r,@RequestBody ProfileInput in) {
        Account a=account(r,"YOUTH");
        if (in.age()==null || in.age()<16 || in.age()>60) fail("Age must be between 16 and 60.");
        YouthProfile p=profile(a);
        boolean fresh=p==null;
        // Account ownership is determined only by profileId, never by an email match.
        List<String> previous=fresh?List.of():names(p.getSkills());
        if (fresh) p=new YouthProfile();
        p.setFullName(required(in.fullName(),120)); p.setEmail(a.email); p.setAge(in.age());
        p.setEducation(required(in.education(),200)); p.setLocation(required(in.location(),200));
        p.setFieldOfStudy(in.fieldOfStudy()); p.setInstitution(in.institution()); p.setGraduationYear(in.graduationYear());
        p.setExperienceLevel(in.experienceLevel()); p.setPreferredJobRole(in.preferredJobRole());
        p.setEmploymentStatus(in.employmentStatus()); p.setSkills(resolve(in.skills()));
        if (fresh) { em.persist(p); a.profileId=p.getId(); em.merge(a); } else em.merge(p);
        if (fresh) notice(a.id,"Your profile is ready. Explore job matches and training.");
        List<String> have=names(p.getSkills());
        Set<String> learning=new LinkedHashSet<>();
        for (Job j:jobs()) for (String skill:names(j.getRequiredSkills()))
            if (overlap(have,List.of(skill)).isEmpty()) learning.add(skill);
        if (!learning.isEmpty() && (fresh || !new HashSet<>(previous).equals(new HashSet<>(have))))
            notice(a.id,"Explore training for "+String.join(", ",learning.stream().limit(3).toList())+".");
        return profileView(p);
    }
    @DeleteMapping("/profile") public void deleteProfile(HttpServletRequest r) {
        Account a=account(r,"YOUTH");
        YouthProfile p=profile(a);
        if (p==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No profile to delete.");
        for (JobApplication x:em.createQuery("select x from JobApplication x where x.accountId=:a",JobApplication.class)
                .setParameter("a",a.id).getResultList()) {
            if (!"WITHDRAWN".equals(x.status)) {
                x.status="WITHDRAWN";
                Job j=get(Job.class,x.jobId);
                if (j.ownerAccountId!=null) notice(j.ownerAccountId,"An application for "+j.getTitle()+" was withdrawn.");
            }
        }
        a.profileId=null; em.merge(a);
        p.getSkills().clear(); em.flush(); em.remove(p);
    }
    private Map<String,Object> jobView(Job j) {
        return map("id",j.getId(),"title",j.getTitle(),"company",j.getCompany(),"location",j.getLocation(),
            "description",j.getDescription(),"requiredSkills",names(j.getRequiredSkills()));
    }
    private List<Job> jobs() { return em.createQuery("select j from Job j order by j.id desc",Job.class).getResultList(); }
    @GetMapping("/jobs") public List<Map<String,Object>> listJobs(HttpServletRequest r) {
        account(r,null); return jobs().stream().map(this::jobView).toList();
    }
    public record JobInput(String title,String company,String location,String description,List<String> skills) {}
    @PostMapping("/jobs") public Map<String,Object> postJob(HttpServletRequest r,@RequestBody JobInput in) {
        Account a=account(r,"EMPLOYER"); Job j=new Job(); j.ownerAccountId=a.id;
        j.setTitle(required(in.title(),200)); j.setCompany(required(in.company(),200)); j.setLocation(required(in.location(),200));
        if (in.description()!=null && in.description().length()>2000) fail("Description is too long.");
        j.setDescription(in.description()); j.setRequiredSkills(resolve(in.skills())); em.persist(j);
        for (Account youth:em.createQuery("select a from Account a where a.role = 'YOUTH'",Account.class).getResultList()) {
            YouthProfile p=profile(youth);
            if (p!=null && !overlap(names(p.getSkills()),names(j.getRequiredSkills())).isEmpty())
                notice(youth.id,"New matching job: "+j.getTitle());
        }
        return jobView(j);
    }
    private List<String> overlap(List<String> a,List<String> b) {
        return b.stream().filter(s->a.stream().anyMatch(t->t.equalsIgnoreCase(s))).toList();
    }
    @GetMapping("/recommendations") public List<Map<String,Object>> recommendations(HttpServletRequest r) {
        Account a=account(r,"YOUTH"); YouthProfile p=profile(a);
        if (p==null) return List.of();
        List<String> have=names(p.getSkills()); List<Map<String,Object>> result=new ArrayList<>();
        List<Job> all=jobs();
        Map<Long,Double> scores=CareerRecommender.score(p,all);
        for (Job j:all) {
            List<String> required=names(j.getRequiredSkills()), matched=overlap(have,required);
            List<String> missing=required.stream().filter(s->!matched.contains(s)).toList();
            Map<String,Object> item=jobView(j);
            item.put("matchPercentage",required.isEmpty()?0:Math.round(100.0*matched.size()/required.size()));
            item.put("matchedSkills",matched); item.put("missingSkills",missing);
            item.put("recommendationScore",scores.get(j.getId()));
            result.add(item);
        }
        result.sort((x,y)->Double.compare(((Number)y.get("recommendationScore")).doubleValue(),((Number)x.get("recommendationScore")).doubleValue()));
        return result;
    }
    @GetMapping("/skill-gap/{jobId}") public Map<String,Object> skillGap(HttpServletRequest r,@PathVariable Long jobId) {
        Account a=account(r,"YOUTH"); YouthProfile p=profile(a);
        if (p==null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Create your profile before analyzing skills.");
        Job j=get(Job.class,jobId);
        List<String> required=names(j.getRequiredSkills());
        List<String> matched=overlap(names(p.getSkills()),required);
        List<String> missing=required.stream().filter(s->!matched.contains(s)).toList();
        return map("jobId",j.getId(),"jobTitle",j.getTitle(),"matchPercentage",required.isEmpty()?0:Math.round(100.0*matched.size()/required.size()),
            "requiredSkills",required,"matchedSkills",matched,"missingSkills",missing);
    }
    @PostMapping("/applications/{jobId}") public Map<String,Object> apply(HttpServletRequest r,@PathVariable Long jobId) {
        Account a=account(r,"YOUTH"); Job j=get(Job.class,jobId);
        if (profile(a)==null) fail("Complete your profile before applying.");
        JobApplication x=em.createQuery("select x from JobApplication x where x.accountId=:a and x.jobId=:j",JobApplication.class)
            .setParameter("a",a.id).setParameter("j",jobId).getResultStream().findFirst().orElse(null);
        if (x!=null && !"WITHDRAWN".equals(x.status)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Already applied.");
        if (x==null) { x=new JobApplication(); x.accountId=a.id; x.jobId=jobId; em.persist(x); }
        x.status="SUBMITTED"; x.createdAt=System.currentTimeMillis();
        notice(a.id,"Application submitted for "+j.getTitle());
        if (j.ownerAccountId!=null) notice(j.ownerAccountId,"New application for "+j.getTitle());
        return map("id",x.id,"status",x.status);
    }
    @GetMapping("/applications") public List<Map<String,Object>> applications(HttpServletRequest r) {
        Account a=account(r,null); List<JobApplication> list;
        if ("YOUTH".equals(a.role)) {
            list=em.createQuery("select x from JobApplication x where x.accountId=:a order by x.id desc",JobApplication.class)
                .setParameter("a",a.id).getResultList();
        } else {
            list=em.createQuery("select x from JobApplication x, Job j where x.jobId=j.id and j.ownerAccountId=:a order by x.id desc",JobApplication.class)
                .setParameter("a",a.id).getResultList();
        }
        List<Map<String,Object>> result=new ArrayList<>();
        for (JobApplication x:list) {
            Job j=get(Job.class,x.jobId);
            Map<String,Object> item=map("id",x.id,"jobId",x.jobId,"jobTitle",j.getTitle(),"status",x.status,"createdAt",x.createdAt);
            if ("EMPLOYER".equals(a.role)) {
                Account candidate=get(Account.class,x.accountId);
                item.put("candidate","WITHDRAWN".equals(x.status)?null:profileView(profile(candidate)));
            }
            result.add(item);
        }
        return result;
    }
    @GetMapping("/my-jobs") public List<Map<String,Object>> myJobs(HttpServletRequest r) {
        Account a=account(r,"EMPLOYER"); return jobs().stream().filter(j->a.id.equals(j.ownerAccountId)).map(this::jobView).toList();
    }
    public record StatusInput(String status) {}
    @PutMapping("/applications/{id}") public Map<String,Object> status(HttpServletRequest r,@PathVariable Long id,@RequestBody StatusInput in) {
        Account a=account(r,"EMPLOYER"); JobApplication x=get(JobApplication.class,id); Job j=get(Job.class,x.jobId);
        if (!a.id.equals(j.ownerAccountId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if ("WITHDRAWN".equals(x.status)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Application was withdrawn.");
        if (!Set.of("REVIEWING","SHORTLISTED","ACCEPTED","REJECTED").contains(Objects.toString(in.status(),""))) fail("Invalid status.");
        x.status=in.status(); notice(x.accountId,"Application for "+j.getTitle()+": "+x.status);
        return map("id",x.id,"status",x.status);
    }
    @GetMapping("/notices") public List<ActivityNotice> notices(HttpServletRequest r) {
        Account a=account(r,null);
        return em.createQuery("select n from ActivityNotice n where n.accountId=:a order by n.id desc",ActivityNotice.class)
            .setParameter("a",a.id).getResultList();
    }
    @PutMapping("/notices/{id}") public void readNotice(HttpServletRequest r,@PathVariable Long id) {
        Account a=account(r,null); ActivityNotice n=get(ActivityNotice.class,id);
        if (!a.id.equals(n.accountId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        n.readFlag=true;
    }

    private record Question(String text,List<String> options,int answer) {}
    private final Map<String,List<Question>> bank=Map.of(
        "MS Excel",List.of(
            new Question("Which formula adds cells A1 through A5?",List.of("=SUM(A1:A5)","=ADD(A1-A5)","=COUNT(A1:A5)"),0),
            new Question("Which reference stays fixed when copied?",List.of("A1","$A$1","A:A"),1),
            new Question("What does AVERAGE return?",List.of("The largest value","The mean","The count"),1)),
        "Programming",List.of(
            new Question("What is a loop used for?",List.of("Repeating instructions","Renaming a file","Encrypting a disk"),0),
            new Question("Which structure chooses between conditions?",List.of("A comment","An if statement","A variable name"),1),
            new Question("What is a function?",List.of("A reusable block of code","A file extension","A syntax error"),0)),
        "Communication",List.of(
            new Question("What helps confirm understanding?",List.of("Interrupting","Paraphrasing","Ignoring feedback"),1),
            new Question("Which is appropriate in a professional email?",List.of("A clear subject","No context","Only emojis"),0),
            new Question("What should guide a presentation?",List.of("Audience needs","Slide count alone","Random ordering"),0)));
    @GetMapping("/assessments") public List<Map<String,Object>> assessments(HttpServletRequest r) {
        account(r,"YOUTH");
        return bank.keySet().stream().sorted().map(k->map("skill",k,"questions",
            bank.get(k).stream().map(q->map("text",q.text(),"options",q.options())).toList())).toList();
    }
    public record Answers(String skill,List<Integer> answers) {}
    @PostMapping("/assessments") public Map<String,Object> grade(HttpServletRequest r,@RequestBody Answers in) {
        Account a=account(r,"YOUTH"); List<Question> qs=bank.get(in.skill());
        if (qs==null || in.answers()==null || in.answers().size()!=qs.size()) fail("Answer all questions.");
        int score=0;
        for (int i=0;i<qs.size();i++) {
            Integer answer=in.answers().get(i);
            if (answer==null || answer<0 || answer>=qs.get(i).options().size()) fail("Invalid answer.");
            if (answer==qs.get(i).answer()) score++;
        }
        AssessmentResult result=new AssessmentResult(); result.accountId=a.id; result.skill=in.skill();
        result.score=score; result.total=qs.size(); result.createdAt=System.currentTimeMillis(); em.persist(result);
        notice(a.id,"Assessment completed: "+in.skill());
        return map("skill",result.skill,"score",score,"total",qs.size());
    }
    @GetMapping("/assessment-results") public List<AssessmentResult> results(HttpServletRequest r) {
        Account a=account(r,"YOUTH");
        return em.createQuery("select x from AssessmentResult x where x.accountId=:a order by x.id desc",AssessmentResult.class)
            .setParameter("a",a.id).getResultList();
    }
}
