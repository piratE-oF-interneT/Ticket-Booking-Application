package com.kp.services;

import com.shared.events.InterviewScheduledEvent;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import static java.awt.SystemColor.text;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendSimpleMessage(InterviewScheduledEvent interviewScheduledEvent) {

        String to = interviewScheduledEvent.getEmail();

        String subject  = "Interview scheduled";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(String.valueOf(interviewScheduledEvent.getMessage()));
        message.setFrom("dummyhotemail@gmail.com");
        mailSender.send(message);
    }
}