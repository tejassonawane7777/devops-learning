package com.dalab.reporting.service.notification.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationProvider implements IEmailNotificationProvider {

    private final JavaMailSender mailSender;

    @Value("${app.notifications.email.from:noreply@dalab.com}")
    private String fromEmail;

    // TODO: Need a way to get the actual email address for a user. 
    // This could be from UserNotificationPreference.channelConfiguration, 
    // or by calling a central User Profile service if one exists.
    private static final String DEFAULT_USER_EMAIL_KEY = "emailAddress"; // Key in UserNotificationPreference.channelConfiguration

    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.EMAIL;
    }

    @Async
    @Override
    public void send(UserNotificationPreference preference, NotificationRequestDTO request) {
        String toEmail = determineEmailAddress(preference);
        if (toEmail == null) {
            log.warn("No email address found for user {} in preference {}. Cannot send email notification.", 
                    preference.getUserId(), preference.getId());
            return;
        }
        sendEmail(toEmail, request.getSubject(), request.getBody(), request.getContentModel() != null); // Assuming HTML if contentModel exists
    }

    @Async
    @Override
    public void sendDirect(NotificationRequestDTO request, String targetEmailAddress) {
        sendEmail(targetEmailAddress, request.getSubject(), request.getBody(), request.getContentModel() != null);
    }

    private String determineEmailAddress(UserNotificationPreference preference) {
        if (preference.getChannelConfiguration() != null && preference.getChannelConfiguration().containsKey(DEFAULT_USER_EMAIL_KEY)) {
            return preference.getChannelConfiguration().get(DEFAULT_USER_EMAIL_KEY);
        }
        // Fallback: query a user service? For now, return null if not in preference.
        log.warn("Email address not found in preference channelConfiguration for user {}.", preference.getUserId());
        return null; 
    }

    private void sendEmail(String to, String subject, String body, boolean isHtml) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8"); // true for multipart

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, isHtml); // if isHtml is true, body should be HTML content

            // TODO: Add support for attachments or more complex HTML templates using contentModel if needed

            mailSender.send(mimeMessage);
            log.info("Email sent to {} with subject: {}", to, subject);
        } catch (MailException | MessagingException e) {
            log.error("Failed to send email to {} with subject: {}. Error: {}", to, subject, e.getMessage(), e);
            // Depending on the exception, might re-throw or handle (e.g., retry logic for MailSendException)
        }
    }
} 