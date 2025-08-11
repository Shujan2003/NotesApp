package com.shujan.notesapp.controller;

import com.shujan.notesapp.model.User;
import com.shujan.notesapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/signup")
    public Map<String, String> signUp(@RequestBody User user) {
        Map<String, String> response = new HashMap<>();

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            response.put("message", "Email already registered!");
            return response;
        }
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            response.put("message", "Username already taken!");
            return response;
        }

        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        userRepository.save(user);

        response.put("message", "User registered successfully!");
        return response;
    }

    @PostMapping("/signin")
    public Map<String, Object> signIn(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        Optional<User> existing = userRepository.findByEmail(user.getEmail());

        if (existing.isPresent()) {
            User dbUser = existing.get();
            if (passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
                response.put("message", "Login successful!");
                response.put("userId", dbUser.getId());  // <-- add this
                response.put("username", dbUser.getUsername()); // optional
                return response;
            }
        }

        response.put("message", "Invalid credentials!");
        return response;
    }

}
