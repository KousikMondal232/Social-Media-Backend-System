package com.socialmedia.socialMedia.repo;

import com.socialmedia.socialMedia.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}