package com.socialmedia.socialMedia.service;

import com.socialmedia.socialMedia.dto.CreatePostRequest;
import com.socialmedia.socialMedia.dto.CreateCommentRequest;
import com.socialmedia.socialMedia.entity.Comment;
import com.socialmedia.socialMedia.entity.InteractionType;
import com.socialmedia.socialMedia.entity.Post;
import com.socialmedia.socialMedia.repo.CommentRepository;
import com.socialmedia.socialMedia.repo.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor

public class PostService {

    private final GuardrailService guardrailService;
    private final ViralityService viralityService;
    private final NotificationService notificationService;

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    private final RedisTemplate<String, Object> redisTemplate;


    public Post createPost(CreatePostRequest request) {

        Post post = Post.builder()
                .authorId(request.getAuthorId())
                .authorType(request.getAuthorType())
                .content(request.getContent())
                .createdAt(LocalDateTime.now())
                .build();

        return postRepository.save(post);
    }


    public Comment addComment(Long postId,
                              CreateCommentRequest request) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));


        guardrailService.checkDepthLevel(
                request.getDepthLevel()
        );

        String userKey =
                "post:" + postId
                        + ":user_comment_count";


        if (request.getAuthorType()
                .name()
                .equals("BOT")) {


            guardrailService.checkCooldown(
                    request.getAuthorId(),
                    post.getAuthorId()
            );


            guardrailService.checkAndIncrementBotReply(
                    postId
            );


            notificationService.handleBotNotification(
                    post.getAuthorId(),
                    "Bot "
                            + request.getAuthorId()
                            + " replied to your post"
            );


            viralityService.updateViralityScore(
                    postId,
                    InteractionType.BOT_REPLY
            );

        } else {


            redisTemplate.opsForValue()
                    .increment(userKey);


            viralityService.updateViralityScore(
                    postId,
                    InteractionType.HUMAN_COMMENT
            );
        }

        Comment comment = Comment.builder()
                .postId(postId)
                .authorId(request.getAuthorId())
                .authorType(request.getAuthorType())
                .content(request.getContent())
                .depthLevel(request.getDepthLevel())
                .createdAt(LocalDateTime.now())
                .build();

        return commentRepository.save(comment);
    }


    public String likePost(Long postId) {

        String likeKey =
                "post:" + postId + ":likes";

        Long count = redisTemplate
                .opsForValue()
                .increment(likeKey);


        viralityService.updateViralityScore(
                postId,
                InteractionType.HUMAN_LIKE
        );

        return "Post liked successfully. Total Likes = "
                + count;
    }
}