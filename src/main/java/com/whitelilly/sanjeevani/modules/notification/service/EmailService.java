// modules/notification/service/EmailService.java
package com.whitelilly.sanjeevani.modules.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.from:noreply@sanjeevani.com}")
    private String fromEmail;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendWelcomeEmail(String toEmail, String name) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail);
            helper.setSubject("Welcome to Sanjeevani Health Platform!");

            // Use String.format instead of formatted() method
            String htmlContent = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; }
                        .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }
                        .button { background: #667eea; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>🌿 Welcome to Sanjeevani!</h1>
                        </div>
                        <div class="content">
                            <h2>Hello %s,</h2>
                            <p>Welcome to Sanjeevani - your partner in health management!</p>
                            <p>We're excited to help you manage your health journey with:</p>
                            <ul>
                                <li>📱 Easy medication tracking</li>
                                <li>💓 Health vitals monitoring</li>
                                <li>🎮 Gamified health goals</li>
                                <li>👨‍⚕️ Doctor connectivity</li>
                            </ul>
                            <p>Get started by completing your health profile and setting up your medications.</p>
                            <br>
                            <p>Stay healthy,<br>The Sanjeevani Team</p>
                        </div>
                    </div>
                </body>
                </html>
                """, name);

            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Welcome email sent to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("Failed to send welcome email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String name, String resetToken) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail);
            helper.setSubject("Reset Your Sanjeevani Password");

            String resetLink = baseUrl + "/reset?token=" + resetToken;

            // Use String.format instead of formatted() method
            String htmlContent = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; }
                        .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }
                        .button { background: #667eea; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block; }
                        .warning { background: #fff3cd; border: 1px solid #ffeaa7; padding: 15px; border-radius: 5px; margin: 20px 0; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>🔐 Password Reset Request</h1>
                        </div>
                        <div class="content">
                            <h2>Hello %s,</h2>
                            <p>We received a request to reset your Sanjeevani account password.</p>
                            <p>Click the button below to reset your password:</p>
                            <p style="text-align: center;">
                                <a href="%s" class="button">Reset Password</a>
                            </p>
                            <p>Or copy this link to your browser:<br>%s</p>
                            <div class="warning">
                                <strong>⚠️ Important:</strong> This link will expire in 1 hour for security reasons.
                            </div>
                            <p>If you didn't request this reset, please ignore this email.</p>
                            <br>
                            <p>Stay secure,<br>The Sanjeevani Team</p>
                        </div>
                    </div>
                </body>
                </html>
                """, name, resetLink, resetLink);

            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Password reset email sent to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("Failed to send password reset email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    @Async
    public void sendPasswordChangedEmail(String toEmail, String name) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail);
            helper.setSubject("Your Sanjeevani Password Has Been Changed");

            // Use String.format instead of formatted() method
            String htmlContent = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background: linear-gradient(135deg, #28a745 0%%, #20c997 100%%); color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; }
                        .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }
                        .warning { background: #fff3cd; border: 1px solid #ffeaa7; padding: 15px; border-radius: 5px; margin: 20px 0; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>✅ Password Updated</h1>
                        </div>
                        <div class="content">
                            <h2>Hello %s,</h2>
                            <p>Your Sanjeevani account password has been successfully changed.</p>
                            <div class="warning">
                                <strong>🔒 Security Notice:</strong> If you didn't make this change, please contact our support team immediately.
                            </div>
                            <p>You can now login to your account with your new password.</p>
                            <br>
                            <p>Stay secure,<br>The Sanjeevani Team</p>
                        </div>
                    </div>
                </body>
                </html>
                """, name);

            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Password changed notification sent to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("Failed to send password changed email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send password changed email", e);
        }
    }

    // modules/notification/service/EmailService.java - Add this method
    @Async
    public void sendMedicationReminderEmail(String toEmail, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setFrom(fromEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Medication reminder email sent to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("Failed to send medication reminder email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send medication reminder email", e);
        }
    }
}