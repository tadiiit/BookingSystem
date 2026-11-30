package com.platform.bookingsystem.auth.service;


import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

       // private final JavaMailSender mailSender;

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

        @Value("${spring.mail.username:}")
        private String fromEmail;

        @Value("${app.backend-url:}")
        private String backendUrl;

        @Value("${app.frontend-url:}")
        private String frontendUrl;

     /*   public void sendVerificationEmail(String email, String token) {

            String verificationLink =
                    backendUrl + "/api/auth/verify-email?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Verify your e-commerce account");

            message.setText(
                    "Welcome!\n\n" +
                            "Please verify your email address using this link:\n" +
                            verificationLink +
                            "\n\nThis link expires in 24 hours."
            );

            mailSender.send(message);
        }   */

    public void sendVerificationEmail(String email, String token) {

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();

        if (mailSender == null) {
            System.out.println("Email disabled. Skipping email.");
            return;
        }

        String verificationLink =
                backendUrl + "/api/auth/verify-email?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Verify your e-commerce account");

        message.setText(
                "Welcome!\n\n" +
                        "Please verify your email address using this link:\n" +
                        verificationLink +
                        "\n\nThis link expires in 24 hours."
        );

        mailSender.send(message);
    }


   /* public void sendPasswordResetEmail(String email, String token) {

            String resetLink =
                    frontendUrl + "/reset-password?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Reset your password");

            message.setText(
                    "We received a request to reset your password.\n\n" +
                            "Open this link to set a new password:\n" +
                            resetLink +
                            "\n\nThis link expires in 15 minutes.\n\n" +
                            "If you did not request this, you can ignore this email."
            );

            mailSender.send(message);
        }
     */
   public void sendPasswordResetEmail(String email, String token) {

       JavaMailSender mailSender = mailSenderProvider.getIfAvailable();

       if (mailSender == null) {
           System.out.println("Email disabled. Skipping email.");
           return;
       }

       String resetLink =
               frontendUrl + "/reset-password?token=" + token;

       SimpleMailMessage message = new SimpleMailMessage();
       message.setFrom(fromEmail);
       message.setTo(email);
       message.setSubject("Reset your password");

       message.setText(
               "We received a request to reset your password.\n\n" +
                       "Open this link to set a new password:\n" +
                       resetLink +
                       "\n\nThis link expires in 15 minutes.\n\n" +
                       "If you did not request this, you can ignore this email."
       );

       mailSender.send(message);
   }
}
