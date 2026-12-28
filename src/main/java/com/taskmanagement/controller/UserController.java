package com.taskmanagement.controller;

import com.taskmanagement.dto.LoginRequest;
import com.taskmanagement.dto.RegisterRequest;
import com.taskmanagement.entity.User;
import com.taskmanagement.security.JwtService;
import com.taskmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    // constructor
    public UserController (UserService userService, JwtService jwtService){
        this.userService = userService;
        this.jwtService  = jwtService;
    }
     //=======================================
    // Register a new user
    //========================================
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterRequest request){

        User user = userService.registerUser(
                request.getFullName(),
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "User registered successfully",
                        "userId", user.getRecordId(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail()
                ));

    }
    //=======================================
    // Login an Existing user
    //========================================
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @Valid @RequestBody LoginRequest request){

        User user = userService.loginUser(
                request.getEmail(),
                request.getPassword()
        );
        // Generate JWT token after successful login
        String token = jwtService.generateToken(user.getEmail());
        return  ResponseEntity
                .ok(Map.of(
                        "message", "Login successful",
                        "userId", user.getRecordId(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail(),
                        "token", token,
                        "tokenType", "Bearer"
                ));

    }
    //=======================
    // TEST
    //=======================
    @GetMapping("/test")
    public ResponseEntity<?> testAuthentication(
            org.springframework.security.core.Authentication authentication

    ){
        return ResponseEntity.ok(Map.of(
                "message","JWT authentication successful!",
                "email", authentication.getName()
        ));
    }
}
