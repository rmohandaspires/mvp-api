package com.mvp.api.application.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendConfirmationEmail(String email, String name) throws EmailSendingException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(email);
            helper.setSubject("Registration Confirmation");
            
            String sanitizedName = HtmlUtils.htmlEscape(name);
            helper.setText("Hello " + sanitizedName + ", your registration was successful!", true);
            
            mailSender.send(message);
            log.info("Confirmation email sent successfully to: {}", email);
        } catch (MessagingException e) {
            log.error("Failed to send confirmation email to: {}", email, e);
            throw new EmailSendingException("Failed to send confirmation email", e);
        }
    }
}
