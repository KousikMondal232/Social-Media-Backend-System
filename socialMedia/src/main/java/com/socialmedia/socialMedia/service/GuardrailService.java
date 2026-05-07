package com.socialmedia.socialMedia.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class GuardrailService {

    private final RedisTemplate<String, Object> redisTemplate;


    public void checkAndIncrementBotReply(Long postId) {

        String key = "post:" + postId + ":bot_count";

        Long count = redisTemplate
                .opsForValue()
                .increment(key);

        if (count != null && count > 100) {


            redisTemplate.opsForValue()
                    .decrement(key);

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Bot reply limit exceeded for this post"
            );
        }
    }


    public void checkDepthLevel(int depthLevel) {

        if (depthLevel > 20) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Comment thread depth cannot exceed 20"
            );
        }
    }


    public void checkCooldown(Long botId,
                              Long humanId) {

        String key =
                "cooldown:bot_" + botId
                        + ":human_" + humanId;

        Boolean success =
                redisTemplate.opsForValue()
                        .setIfAbsent(
                                key,
                                "ACTIVE",
                                Duration.ofMinutes(10)
                        );

        if (Boolean.FALSE.equals(success)) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Bot is on cooldown for this human"
            );
        }
    }
}