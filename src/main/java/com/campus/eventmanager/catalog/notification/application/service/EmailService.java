package com.campus.eventmanager.catalog.notification.application.service;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
}
