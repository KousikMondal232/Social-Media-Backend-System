package com.socialmedia.socialMedia.service;

import com.socialmedia.socialMedia.entity.InteractionType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViralityService {

    private final RedisTemplate<String, Object> redisTemplate;

    public void updateViralityScore(Long postId,
                                    InteractionType interactionType) {

        String key =
                "post:" + postId + ":virality_score";

        int points = switch (interactionType) {

            case BOT_REPLY -> 1;

            case HUMAN_LIKE -> 20;

            case HUMAN_COMMENT -> 50;
        };

        redisTemplate.opsForValue()
                .increment(key, points);
    }
}