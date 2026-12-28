package com.netflix.clone.com.netflix.clone.Service;

public interface EmailService {

    void sendVerificationEmail(String toEmail,String token);

    void sendPasswordResetEmail(String toEmail,String token);
}
