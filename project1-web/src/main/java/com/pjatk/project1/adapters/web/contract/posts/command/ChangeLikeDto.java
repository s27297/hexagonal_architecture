package com.pjatk.project1.adapters.web.contract.posts.command;

import com.pjatk.project1.domain.Post;

public record ChangeLikeDto(String user_id, int value) {
    public static Post.Like to(ChangeLikeDto likeDto){
        return new Post.Like(null, likeDto.user_id(), likeDto.value());
    }
}
