package com.cinematch.controller;

import com.cinematch.dto.LoginRequest;
import com.cinematch.dto.RegisterRequest;
import com.cinematch.entity.User;
import com.cinematch.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;


    public AuthController(UserService userService){
        this.userService=userService;
    }
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest request){
        User user=userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message","user registered Sucessfully",
                        "userId",user.getUserId(),
                        "name",user.getName(),
                        "email",user.getEmail()
                ));
    }
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @Valid @RequestBody LoginRequest request){
        String token=userService.loginUser(
                request.getEmail(),
                request.getPassword()
        );
        return ResponseEntity.ok(
                Map.of(
                        "message","Login successful",
                        "token",token
                )
        );
    }
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {

        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return ResponseEntity.ok(
                Map.of(
                        "message", "Authentication successful",
                        "email", email
                )
        );
    }


}
