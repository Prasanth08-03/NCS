package com.netflix.clone.com.netflix.clone.ServiceImpl;

import com.netflix.clone.com.netflix.clone.Service.EmailService;
import com.netflix.clone.com.netflix.clone.exception.EmailNotVerifiedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {


    private static final Logger logger=LoggerFactory.getLogger(EmailServiceImpl.class);
    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.frontend.url:http://localhost:8083}")
     private String frontEndUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendVerificationEmail(String toEmail, String token) {

        try {
            SimpleMailMessage message=new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Netflix clone - verify your Email");

            String verificationLink =frontEndUrl + "/verify-email?token="+token;

            String emailBody=
                    "welcome to Netflix Clone!\n\n"

                    +"Thank you for Registering.Please verify your email address by clicking the link below:\n\n"
                    +verificationLink
                    +"\n\n"
                    +"This link will expiry in 24 hours"
                    +"If you didn't create this account,please ignore this email.\n\n"
                    +"Best regards,\n"
                    +"Netflix Clone Team";
            message.setText(emailBody);
            mailSender.send(message);
            logger.info("verification emil sent to {}",toEmail);


        } catch (Exception ex) {
             logger.error("Failed to send verification email to {}:{}",toEmail,ex.getMessage(),ex);
             throw new EmailNotVerifiedException("Failed to send verification email");
        }
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String token) {
          try{
             SimpleMailMessage message=new SimpleMailMessage();
              message.setFrom(fromEmail);
              message.setTo(toEmail);
              message.setSubject("Netflix Clone - Password Reset");

              String restLink = frontEndUrl+"/reset-password?token="+token;

              String emailBody =
                      "Hi,\n\n"
                      +"We received a request to reset your password.Click the link below to reset it:\n\n"
                      +restLink
                      +"\n\n"
                      +"This link will expiry in 1 hour.\n\n"
                      +"If you didn't request a password reset , please ignore this email.\n\n"
                      +"Best regards,\n"
                      +"Netflix Clone Team";
              message.setText(emailBody);
              mailSender.send(message);

              logger.info("Password reset email sent to {}",toEmail);

          } catch (Exception ex) {
                logger.error("Failed to send password reset email to {}:{}",toEmail,ex.getMessage(),ex);
                throw new RuntimeException("Failed to send password reset email");
          }
    }
}
