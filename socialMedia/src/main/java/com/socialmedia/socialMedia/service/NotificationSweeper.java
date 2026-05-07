package com.socialmedia.socialMedia.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class NotificationSweeper {

    private final RedisTemplate<String, Object> redisTemplate;


    @Scheduled(fixedRate = 300000)

    public void sweepNotifications() {

        Set<String> keys = redisTemplate.keys(
                "user:*:pending_notifs"
        );

        if (keys == null || keys.isEmpty()) {
            return;
        }

        for (String key : keys) {

            List<Object> notifications =
                    redisTemplate.opsForList()
                            .range(key, 0, -1);

            if (notifications == null
                    || notifications.isEmpty()) {
                continue;
            }

            int count = notifications.size();

            String firstMessage =
                    notifications.get(0).toString();

            System.out.println(
                    "Summarized Push Notification: "
                            + firstMessage
                            + " and "
                            + (count - 1)
                            + " others interacted with your posts."
            );


            redisTemplate.delete(key);
        }
    }
}
