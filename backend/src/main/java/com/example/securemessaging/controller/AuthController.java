package com.example.securemessaging.controller;

import com.example.securemessaging.model.User;
import com.example.securemessaging.repository.UserRepository;
import com.example.securemessaging.security.CryptoUtil;
import com.example.securemessaging.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CryptoUtil cryptoUtil;

    @Autowired
    private JwtUtil jwtUtil;

    // Temporary storage for challenges. In production, use Redis!
    private final ConcurrentHashMap<String, String> challenges = new ConcurrentHashMap<>();

    public static class RegisterRequest {
        public String username;
        public String publicKey; // Base64 encoded SubjectPublicKeyInfo
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepository.existsById(req.username)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username taken");
        }
        User user = new User(req.username, req.publicKey);
        userRepository.save(user);
        return ResponseEntity.ok("Registered successfully");
    }

    @GetMapping("/challenge/{username}")
    public ResponseEntity<?> getChallenge(@PathVariable("username") String username) {
        Optional<User> userOpt = userRepository.findById(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        String challenge = UUID.randomUUID().toString();
        challenges.put(username, challenge);
        
        Map<String, String> response = new HashMap<>();
        response.put("challenge", challenge);
        response.put("publicKey", userOpt.get().getPublicKey());
        return ResponseEntity.ok(response);
    }

    public static class LoginRequest {
        public String username;
        public String signature; // Base64 encoded
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        String challenge = challenges.get(req.username);
        if (challenge == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No active challenge");
        }

        Optional<User> userOpt = userRepository.findById(req.username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        boolean isValid = cryptoUtil.verifySignature(userOpt.get().getPublicKey(), challenge, req.signature);

        if (isValid) {
            challenges.remove(req.username);
            String token = jwtUtil.generateToken(req.username);
            Map<String, String> res = new HashMap<>();
            res.put("token", token);
            return ResponseEntity.ok(res);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
        }
    }
}
