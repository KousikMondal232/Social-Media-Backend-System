package com.socialmedia.socialMedia.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final RedisTemplate<String, Object> redisTemplate;

    public void handleBotNotification(Long userId,
                                      String message) {

        String cooldownKey =
                "user:" + userId + ":notif_cooldown";

        String pendingListKey =
                "user:" + userId + ":pending_notifs";

        Boolean cooldownExists =
                redisTemplate.hasKey(cooldownKey);


        if (Boolean.TRUE.equals(cooldownExists)) {

            redisTemplate.opsForList()
                    .rightPush(pendingListKey, message);

            System.out.println(
                    "Notification queued for user "
                            + userId
            );

        } else {


            System.out.println(
                    "Push Notification Sent to User "
                            + userId
                            + " : "
                            + message
            );

            //cooldown
            redisTemplate.opsForValue().set(
                    cooldownKey,
                    "ACTIVE",
                    Duration.ofMinutes(15)
            );
        }
    }
}
