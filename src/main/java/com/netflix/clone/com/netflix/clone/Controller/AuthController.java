package com.netflix.clone.com.netflix.clone.Controller;

import com.netflix.clone.com.netflix.clone.Service.AuthService;
import com.netflix.clone.com.netflix.clone.dto.request.*;
import com.netflix.clone.com.netflix.clone.dto.response.EmailValidationResponse;
import com.netflix.clone.com.netflix.clone.dto.response.LogInResponse;
import com.netflix.clone.com.netflix.clone.dto.response.MessageResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signUp")
    public ResponseEntity<MessageResponse> signUp(@Valid @RequestBody UserRequest userRequest){
        return ResponseEntity.ok(authService.signUp(userRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<LogInResponse> login(@Valid @RequestBody LogInRequest logInRequest){
        LogInResponse response=authService.login(logInRequest.getEmail(),logInRequest.getPassword());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate-email")
    public ResponseEntity<EmailValidationResponse> validateEmail(@RequestParam String email){
        return ResponseEntity.ok(authService.validateEmail(email));
    }

   @GetMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(@RequestParam String token){
        return ResponseEntity.ok(authService.verifyEmail(token));
   }

   @PostMapping("/resend-verification")
    public ResponseEntity<MessageResponse> resendVerification(@Valid @RequestBody EmailRequest emailRequest){
        return ResponseEntity.ok(authService.resendVerificationEmail(emailRequest.getEmail()));
   }
   @PostMapping("/forgot-Password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody EmailRequest emailRequest){
        return ResponseEntity.ok(authService.forgotPassword(emailRequest.getEmail()));
   }

   @PostMapping("/reset-Password")
     public  ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest){
        return ResponseEntity.ok(authService.resetPassword(resetPasswordRequest.getToken(),resetPasswordRequest.getNewPassword()));
   }

   @PostMapping("/change-Password")
    public  ResponseEntity<?> changePassword(
           Authentication authentication,
           @Valid @RequestBody ChangePasswordRequest changePasswordRequest) {

        String email=authentication.getName();

        return ResponseEntity.ok(
                authService.ChangePassword(
                        email,
                        changePasswordRequest.getCurrentPassword(),
                        changePasswordRequest.getNewPassword()
                )
        );
   }

   @GetMapping("/current-user")
    public ResponseEntity<LogInResponse> currentUser(Authentication authentication){
        String email = authentication.getName();
        return ResponseEntity.ok(authService.currentUser(email));
   }
}
