package com.socialmedia.socialMedia.dto;

import com.socialmedia.socialMedia.entity.AuthorType;
import lombok.Data;

@Data
public class CreateCommentRequest {

    private Long authorId;

    private AuthorType authorType;

    private String content;

    private int depthLevel;
}
