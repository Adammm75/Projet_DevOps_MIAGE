package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.Notification;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CollaborationNotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void notify(User user, Cours course, String title, String content) {
        Notification notification = Notification.builder()
                .user(user)
                .relatedCourse(course)
                .type("COLLABORATION")
                .title(title)
                .content(content)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }
}
