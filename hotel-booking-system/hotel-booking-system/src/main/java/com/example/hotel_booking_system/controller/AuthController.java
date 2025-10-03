package com.example.hotel_booking_system.controller;

import com.example.hotel_booking_system.entity.Role;
import com.example.hotel_booking_system.entity.User;
import com.example.hotel_booking_system.service.UserService;
import com.example.hotel_booking_system.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    // ✅ Signup
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String roleStr = request.getOrDefault("role", "USER").toUpperCase();

        Role role;
        try {
            role = Role.valueOf(roleStr);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid role. Allowed values: USER, ADMIN");
        }

        User user = userService.registerUser(email, password, role);
        return ResponseEntity.ok("User registered successfully with email: " + user.getEmail());
    }

    // ✅ Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Invalid email or password");
        }

        UserDetails userDetails = userService.loadUserByUsername(email);
        String role = userService.findByEmail(email).get().getRole().name();
        String token = jwtUtil.generateToken(userDetails.getUsername(), role);

        return ResponseEntity.ok(Map.of("token", token));
    }
}










//package com.example.hotel_booking_system.controller;
//
//import com.example.hotel_booking_system.dto.LoginRequest;
//import com.example.hotel_booking_system.dto.SignupRequest;
//import com.example.hotel_booking_system.entity.Role;
//import com.example.hotel_booking_system.entity.User;
//import com.example.hotel_booking_system.repository.UserRepository;
//import com.example.hotel_booking_system.service.UserService;
//import com.example.hotel_booking_system.util.JwtUtil;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/auth")
//public class AuthController {
//
//    @Autowired
//    private UserService userService;
//
//    @Autowired
//    private UserRepository userRepo;
//
//    @Autowired
//    private PasswordEncoder encoder;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @PostMapping("/signup")
//    public ResponseEntity<String> signup(@RequestBody SignupRequest req) {
//        try {
//            userService.registerUser(req.getEmail(), req.getPassword(), Role.USER);
//            return ResponseEntity.ok("User registered successfully!");
//        } catch (RuntimeException e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<String> login(@RequestBody LoginRequest req) {
//        try {
//            User user = userRepo.findByEmail(req.getEmail())
//                    .orElseThrow(() -> new RuntimeException("User not found"));
//
//            if (encoder.matches(req.getPassword(), user.getPassword())) {
//                String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
//                return ResponseEntity.ok(token);
//            } else {
//                return ResponseEntity.badRequest().body("Invalid credentials!");
//            }
//        } catch (RuntimeException e) {
//            return ResponseEntity.badRequest().body("Invalid credentials!");
//        }
//    }
//}