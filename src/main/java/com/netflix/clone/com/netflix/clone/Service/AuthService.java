package com.netflix.clone.com.netflix.clone.Service;

import com.netflix.clone.com.netflix.clone.dto.request.UserRequest;
import com.netflix.clone.com.netflix.clone.dto.response.EmailValidationResponse;
import com.netflix.clone.com.netflix.clone.dto.response.LogInResponse;
import com.netflix.clone.com.netflix.clone.dto.response.MessageResponse;
import jakarta.validation.Valid;

public interface AuthService  {
    MessageResponse signUp(@Valid UserRequest userRequest);

    LogInResponse login(String email,String password);

    EmailValidationResponse validateEmail(String email);


  MessageResponse verifyEmail(String token);

    MessageResponse resendVerificationEmail(String email);

    MessageResponse forgotPassword(String email);

    MessageResponse resetPassword( String token,String newPassword);

    MessageResponse ChangePassword(String email,  String currentPassword,  String newPassword);

    LogInResponse currentUser(String email);
}
