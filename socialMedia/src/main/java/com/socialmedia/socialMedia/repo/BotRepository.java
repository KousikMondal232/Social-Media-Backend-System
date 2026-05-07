package com.socialmedia.socialMedia.repo;

import com.socialmedia.socialMedia.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BotRepository extends JpaRepository<Bot, Long> {
}