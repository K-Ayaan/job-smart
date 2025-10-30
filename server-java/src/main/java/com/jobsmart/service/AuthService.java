package com.jobsmart.service;

import com.jobsmart.model.User;
import com.jobsmart.model.UserProfile;
import com.jobsmart.repository.UserRepository;
import com.jobsmart.repository.UserProfileRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    @Transactional
    public User register(String username, String email, String password, String location, List<String> skills) {
        // Check if email exists
        if (users.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        String hash = encoder.encode(password);
        User user = User.builder()
                .username(username)
                .email(email)
                .password(hash)
                .role(User.Role.USER)
                .build();
        user = users.save(user);

        // Java 8 compatible: use empty ArrayList instead of List.of()
        List<String> skillList = skills != null ? skills : new ArrayList<String>();

        UserProfile profile = UserProfile.builder()
                .userId(user.getId())
                .preferredLocation(location != null ? location : "")
                .skillsCsv(String.join(",", skillList))
                .experienceYears(0)
                .build();
        profiles.save(profile);

        return user;
    }

    public Map<String, Object> login(String email, String password) {
        User u = users.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        String stored = u.getPassword();
        boolean matches = stored.startsWith("$2a$") ? encoder.matches(password, stored) : password.equals(stored);
        if (!matches)
            throw new RuntimeException("Invalid credentials");


        String token = UUID.randomUUID().toString();
        tokens.put(token, u.getId());

        Map<String, Object> res = new HashMap<>();
        res.put("token", token);

        UserProfile profile = profiles.findByUserId(u.getId()).orElse(null);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", u.getId());
        userMap.put("username", u.getUsername());
        userMap.put("email", u.getEmail());

        if (profile != null) {
            userMap.put("location", profile.getPreferredLocation());
            userMap.put("skills", profile.getSkillsCsv());
        }

        res.put("user", userMap);
        return res;
    }

    public Optional<User> getUserByToken(String token) {
        // Java 8 compatible: replace isBlank() with trim().isEmpty()
        if (token == null || token.trim().isEmpty()) return Optional.empty();
        Long uid = tokens.get(token);
        if (uid == null) return Optional.empty();
        return users.findById(uid);
    }

    public Optional<UserProfile> getProfile(Long userId) {
        return profiles.findByUserId(userId);
    }

    public void saveProfile(UserProfile profile) {
        profiles.save(profile);
    }
}
