package com.netflix.clone.com.netflix.clone.ServiceImpl;

import com.netflix.clone.com.netflix.clone.Entity.User;
import com.netflix.clone.com.netflix.clone.Security.JwtUtil;
import com.netflix.clone.com.netflix.clone.Service.AuthService;
import com.netflix.clone.com.netflix.clone.Service.EmailService;
import com.netflix.clone.com.netflix.clone.Util.ServiceUtil;
import com.netflix.clone.com.netflix.clone.dao.UserRepository;
import com.netflix.clone.com.netflix.clone.dto.request.UserRequest;
import com.netflix.clone.com.netflix.clone.dto.response.EmailValidationResponse;
import com.netflix.clone.com.netflix.clone.dto.response.LogInResponse;
import com.netflix.clone.com.netflix.clone.dto.response.MessageResponse;
import com.netflix.clone.com.netflix.clone.enums.Role;
import com.netflix.clone.com.netflix.clone.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;
   @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EmailService emailService;

  @Autowired
    private JwtUtil jwtUtil;

  @Autowired
  private ServiceUtil serviceUtil;

    @Override
    public MessageResponse signUp(UserRequest userRequest) {

        if(userRepository.existsByEmail(userRequest.getEmail())){
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = new User();
        user.setEmail(passwordEncoder.encode(userRequest.getEmail()));
        user.setPassword(userRequest.getPassword());
        user.setFullName(userRequest.getFullName());
        user.setRole(Role.USER);
        user.setActive(true);
         user.setEmailVerified(false);
         String verificationToken= UUID.randomUUID().toString();
         user.setVerificationToken(verificationToken);
         user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
         userRepository.save(user);
         emailService.sendVerificationEmail(userRequest.getEmail(),verificationToken);
        return new MessageResponse("Registration Successfully! Please check your email verify ur account");
    }

    @Override
    public LogInResponse login(String email, String password) {
         User user=userRepository
                 .findByEmail(email)
                 .filter(u -> passwordEncoder.matches(password,u.getPassword()))
                 .orElseThrow(()-> new BadCredentialException("Invalid email or Password"));

       if(!user.isActive()){
           throw new AccountDeactivatedException("Your account has been deactivated.Please contact support for assistance.");
       }

       if(!user.isEmailVerified()){
           throw new EmailNotVerifiedException(
                   "Please verify ur email address before logging in.Check ur inbox for the verification link"
           );
       }
        String token = jwtUtil.generateToken(user.getEmail(),user.getRole().name());
        return new LogInResponse(token, user.getEmail(), user.getFullName(), user.getRole().name());
    }

    @Override
    public EmailValidationResponse validateEmail(String email) {
        boolean  exists= userRepository.existsByEmail(email);
        return new EmailValidationResponse(exists,!exists);
    }

    @Override
    public MessageResponse verifyEmail(String token) {
        User user =
                userRepository
                        .findByVerificationToken(token)
                        .orElseThrow(()->new InvalidTokenException("Invalid or expiry  verification token."));

        if(user.getVerificationTokenExpiry() == null || user.getVerificationTokenExpiry().isBefore(Instant.now())){
            throw new InvalidTokenException("verification link has been expired.Pleas request new one");
        }
        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        userRepository.save(user);
        return new MessageResponse("Email verified successfully! you can login now.");
    }

    @Override
    public MessageResponse resendVerificationEmail(String email) {
       User user = serviceUtil.getUserByEmailOrException(email);

       String verificationToken = UUID.randomUUID().toString();
       user.setVerificationToken(verificationToken);
       user.setVerificationTokenExpiry(Instant.now().plusSeconds(86400));
       userRepository.save(user);
       emailService.sendVerificationEmail(email,verificationToken);

       return new MessageResponse("Verification email resent successfully! please check your inbox..");
    }

    @Override
    public MessageResponse forgotPassword(String email) {
       User user=serviceUtil.getUserByEmailOrException(email);
       String resetPassword =UUID.randomUUID().toString();
       user.setPasswordResetToken(resetPassword);
       user.setPasswordResetTokenExpiry(Instant.now().plusSeconds(3600));
       userRepository.save(user);
       emailService.sendPasswordResetEmail(email,resetPassword);

       return new MessageResponse("Password reset email sent successfully! Please check ur inbox.");
    }

    @Override
    public MessageResponse resetPassword(String token, String newPassword) {
        User user =
                userRepository
                        .findByPasswordResetToken(token)
                        .orElseThrow(()-> new InvalidTokenException("Invalid  or expired reset token."));

        if(user.getPasswordResetTokenExpiry()==null || user.getPasswordResetTokenExpiry().isBefore(Instant.now())){
            throw  new InvalidTokenException("Reset has been expired.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);

        return new MessageResponse("Password reset successfully.You can login in with your new Password.");
    }

    @Override
    public MessageResponse ChangePassword(String email, String currentPassword, String newPassword) {
        User user= serviceUtil.getUserByEmailOrException(email);

        if(!passwordEncoder.matches(currentPassword,user.getPassword())){
            throw  new InvalidCredentialException("Current Password is incoreect.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return new MessageResponse("Password changed successfully");
    }

    @Override
    public LogInResponse currentUser(String email) {
        User user=serviceUtil.getUserByEmailOrException(email);
        return  new LogInResponse(null, user.getEmail(), user.getFullName(), user.getRole().name());
    }

}
