package com.kp.services;

import com.shared.events.InterviewScheduledEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumer {

    private final EmailService emailService;

    @KafkaListener(topics = "interview-scheduled-events" , groupId = "notification-service")

    public void sendNotification(InterviewScheduledEvent interviewScheduledEvent){

        emailService.sendSimpleMessage(interviewScheduledEvent);
    }

}

