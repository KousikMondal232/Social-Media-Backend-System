package com.socialmedia.socialMedia.repo;

import com.socialmedia.socialMedia.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}