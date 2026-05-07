package com.socialmedia.socialMedia.repo;

import com.socialmedia.socialMedia.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
