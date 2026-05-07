package com.socialmedia.socialMedia.controller;

import com.socialmedia.socialMedia.dto.CreateCommentRequest;
import com.socialmedia.socialMedia.dto.CreatePostRequest;
import com.socialmedia.socialMedia.entity.Comment;
import com.socialmedia.socialMedia.entity.Post;
import com.socialmedia.socialMedia.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public Post createPost(@RequestBody CreatePostRequest request) {

        return postService.createPost(request);
    }

    @PostMapping("/{postId}/comments")
    public Comment addComment(
            @PathVariable Long postId,
            @RequestBody CreateCommentRequest request) {

        return postService.addComment(postId, request);
    }

    @PostMapping("/{postId}/like")
    public String likePost(@PathVariable Long postId) {

        return postService.likePost(postId);
    }
}