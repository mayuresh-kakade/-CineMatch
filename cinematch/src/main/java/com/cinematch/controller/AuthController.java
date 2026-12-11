package com.cinematch.controller;

import com.cinematch.dto.LoginRequest;
import com.cinematch.dto.ProfileResponse;
import com.cinematch.dto.RegisterRequest;
import com.cinematch.dto.UpdateProfileRequest;
import com.cinematch.entity.User;
import com.cinematch.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    public ResponseEntity<ProfileResponse> getProfile(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                userService.getProfile(email)
        );
    }

    @PutMapping("/profile")
    public ResponseEntity<ProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                userService.updateProfile(email, request)
        );
    }

}
