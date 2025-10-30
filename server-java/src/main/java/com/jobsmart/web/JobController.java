package com.jobsmart.web;

import com.jobsmart.model.Job;
import com.jobsmart.model.User;
import com.jobsmart.model.UserProfile;
import com.jobsmart.repository.JobRepository;
import com.jobsmart.service.AuthService;
import com.jobsmart.service.GeminiService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    @Value("${jobsmart.admin.api-key}")
    private String adminKey;

    private final JobRepository jobs;
    private final AuthService auth;
    private final GeminiService gemini;

    private boolean isAdmin(String header) {
        return header != null && header.equals(adminKey);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestHeader(value="X-Admin-Key", required=false) String key, @RequestBody Job job) {
        if (!isAdmin(key)) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Forbidden");
            return ResponseEntity.status(403).body(error);
        }
        return ResponseEntity.ok(jobs.save(job));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestHeader(value="X-Admin-Key", required=false) String key,
                                    @PathVariable Long id,
                                    @RequestBody Job body) {
        if (!isAdmin(key)) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Forbidden");
            return ResponseEntity.status(403).body(error);
        }

        Optional<Job> opt = jobs.findById(id);
        if (!opt.isPresent()) return ResponseEntity.notFound().build();

        Job existing = opt.get();
        existing.setTitle(body.getTitle());
        existing.setCompany(body.getCompany());
        existing.setLocation(body.getLocation());
        existing.setExperienceRequired(body.getExperienceRequired());
        existing.setSkillsCsv(body.getSkillsCsv());
        existing.setDescription(body.getDescription());
        existing.setSalaryRange(body.getSalaryRange());
        existing.setStatus(body.getStatus());

        return ResponseEntity.ok(jobs.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@RequestHeader(value="X-Admin-Key", required=false) String key,
                                    @PathVariable Long id) {
        if (!isAdmin(key)) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Forbidden");
            return ResponseEntity.status(403).body(error);
        }

        jobs.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam(value = "location", required = false) String location,
                                    @RequestParam(value = "skills", required = false) String skills,
                                    @RequestParam(value = "experience", required = false) Integer experience) {

        List<String> skillSet = normalizeSkills(skills);
        List<Job> all = jobs.findAll();
        List<Job> filtered = all.stream().filter(j -> {
            boolean locOk = location == null || location.trim().isEmpty() || j.getLocation().toLowerCase().contains(location.toLowerCase());
            boolean expOk = experience == null || experience <= (j.getExperienceRequired() == null ? 0 : j.getExperienceRequired());
            boolean skillOk = skillSet.isEmpty() || intersects(skillSet, normalizeSkills(j.getSkillsCsv()));
            return locOk && expOk && skillOk;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(filtered);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<?> recommendations(@RequestHeader(value="X-Auth-Token", required=false) String token) {
        Optional<User> userOpt = auth.getUserByToken(token);
        if (!userOpt.isPresent()) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(401).body(error);
        }

        Long uid = userOpt.get().getId();
        Optional<UserProfile> profileOpt = auth.getProfile(uid);

        // Java 8: replace List.of() with new ArrayList<>()
        List<String> userSkills = profileOpt.isPresent() ?
                normalizeSkills(profileOpt.get().getSkillsCsv()) : new ArrayList<String>();
        String userLoc = profileOpt.isPresent() ? profileOpt.get().getPreferredLocation().toLowerCase() : "";

        List<Job> all = jobs.findAll();
        List<Map<String,Object>> scored = new ArrayList<>();
        for (Job j : all) {
            List<String> jobSkills = normalizeSkills(j.getSkillsCsv());
            long skillHits = jobSkills.stream().filter(userSkills::contains).count();
            boolean locMatch = !userLoc.trim().isEmpty() && j.getLocation().toLowerCase().contains(userLoc);

            int score = (int)skillHits * 10 + (locMatch ? 20 : 0);
            Map<String,Object> map = new HashMap<>();
            map.put("job", j);
            map.put("score", score);
            scored.add(map);
        }

        scored.sort(new Comparator<Map<String,Object>>() {
            @Override
            public int compare(Map<String,Object> a, Map<String,Object> b) {
                return ((Integer)b.get("score")).compareTo((Integer)a.get("score"));
            }
        });

        return ResponseEntity.ok(scored);
    }

    private List<String> normalizeSkills(String csv) {
        if (csv == null || csv.trim().isEmpty()) return new ArrayList<String>();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(new java.util.function.Predicate<String>() {
                    @Override
                    public boolean test(String s) {
                        return s != null && !s.trim().isEmpty();
                    }
                })
                .distinct()
                .collect(Collectors.toList()); // Java 8 compatible
    }

    private boolean intersects(List<String> a, List<String> b) {
        Set<String> set = new HashSet<>(a);
        for (String x : b) if (set.contains(x)) return true;
        return false;
    }

    @GetMapping("/insights/{jobId}")
    public ResponseEntity<?> getJobInsights(@RequestHeader(value="X-Auth-Token", required=false) String token,
                                            @PathVariable Long jobId) {
        Optional<User> userOpt = auth.getUserByToken(token);
        if (!userOpt.isPresent()) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(401).body(error);
        }

        Optional<Job> jobOpt = jobs.findById(jobId);
        if (!jobOpt.isPresent()) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Job not found");
            return ResponseEntity.status(404).body(error);
        }

        Long uid = userOpt.get().getId();
        Optional<UserProfile> profileOpt = auth.getProfile(uid);
        String userSkills = profileOpt.isPresent() ? profileOpt.get().getSkillsCsv() : "";

        Job job = jobOpt.get();
        String insights = gemini.generateJobInsights(userSkills, job.getTitle(), job.getDescription(), job.getSkillsCsv());

        Map<String, Object> response = new HashMap<>();
        response.put("jobId", jobId);
        response.put("insights", insights);

        return ResponseEntity.ok(response);
    }
}





