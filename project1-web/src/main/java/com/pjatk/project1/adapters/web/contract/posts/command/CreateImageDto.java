package com.pjatk.project1.adapters.web.contract.posts.command;


import com.pjatk.project1.domain.Post;

public record CreateImageDto(String nazwa, String url)  {
    public static Post.Image to(CreateImageDto dto) {
        return new Post.Image(null, dto.nazwa, dto.url);
    }
}
