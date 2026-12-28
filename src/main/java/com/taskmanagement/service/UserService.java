package com.taskmanagement.service;

import com.taskmanagement.entity.User;
import com.taskmanagement.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    //==========================================
    // Register a new user
    //==========================================
    public User registerUser(String fullName, String email, String password){

        // check if email already exists.
        if(userRepository.existsByEmail(email)){
            throw new RuntimeException("Email already registered!");
        }

        // Create a new user
        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);

        // Convert plain password into a BCrypt hash
        user.setPasswordHash(passwordEncoder.encode(password));

        // Save user in PostgreSQL
        return userRepository.save(user);
    }
    //==========================================
    // Login an existing user
    //==========================================
    public User loginUser(String email, String password){

        // find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Invalid email or password"));

        // Verify plain password with stored BCrypt hash
        if(!passwordEncoder.matches(password,user.getPasswordHash())){
            throw  new RuntimeException("Invalid email or password");
        }
        return user;
    }
}
