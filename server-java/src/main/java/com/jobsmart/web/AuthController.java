package com.jobsmart.web;

import com.jobsmart.model.User;
import com.jobsmart.service.AuthService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService auth;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterReq req) {
        if (req.password == null || req.password.length() < 6) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Password must be at least 6 chars");
            return ResponseEntity.badRequest().body(error);
        }

        // Java 8 compatible: replace List.of() with new ArrayList<>()
        List<String> skills = req.skills != null ? req.skills : new ArrayList<String>();

        User u = auth.register(req.username, req.email, req.password, req.location, skills);

        Map<String, Object> res = new HashMap<>();
        res.put("id", u.getId());
        res.put("email", u.getEmail());
        res.put("username", u.getUsername());

        return ResponseEntity.ok(res);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        try {
            return ResponseEntity.ok(auth.login(req.email, req.password));
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid credentials");
            return ResponseEntity.status(401).body(error);
        }
    }

    @Data
    public static class RegisterReq {
        @NotBlank public String username;
        @Email @NotBlank public String email;
        @NotBlank public String password;
        public String location;
        public List<String> skills;
    }

    @Data
    public static class LoginReq {
        @Email @NotBlank public String email;
        @NotBlank public String password;
    }

    @PutMapping("/update-skills")
    public ResponseEntity<?> updateSkills(@RequestHeader(value="X-Auth-Token", required=false) String token,
                                          @RequestBody Map<String, Object> body) {
        Optional<User> userOpt = auth.getUserByToken(token);
        if (!userOpt.isPresent()) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(401).body(error);
        }

        Long uid = userOpt.get().getId();
        Optional<com.jobsmart.model.UserProfile> profileOpt = auth.getProfile(uid);

        if (!profileOpt.isPresent()) {
            Map<String,String> error = new HashMap<>();
            error.put("error", "Profile not found");
            return ResponseEntity.status(404).body(error);
        }

        com.jobsmart.model.UserProfile profile = profileOpt.get();
        if (body.containsKey("skills")) {
            @SuppressWarnings("unchecked")
            List<String> skills = (List<String>)body.get("skills");
            profile.setSkillsCsv(String.join(",", skills));
        }

        auth.saveProfile(profile);
        return ResponseEntity.ok(Map.of("message", "Skills updated successfully"));
    }
}
