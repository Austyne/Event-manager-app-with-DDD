package com.campus.eventmanager.catalog.notification.presentation.controller;

import com.campus.eventmanager.catalog.notification.application.dto.NotificationResponse;
import com.campus.eventmanager.catalog.notification.application.service.contract.NotificationQueryService;
import com.campus.eventmanager.catalog.notification.presentation.dto.NotificationWebResponse;
import com.campus.eventmanager.catalog.notification.presentation.mapper.NotificationRestMapper;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationQueryService notificationQueryService;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationRestMapper notificationRestMapper;

    @GetMapping
    public ResponseEntity<List<NotificationWebResponse>> getMyNotifications() {
        UserId currentUserId = currentUserProvider.getCurrentUserId();
        List<NotificationResponse> notifications = notificationQueryService.getUserNotifications(currentUserId);
        
        List<NotificationWebResponse> response = notifications.stream()
                .map(notificationRestMapper::toWebResponse)
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(response);
    }
}
