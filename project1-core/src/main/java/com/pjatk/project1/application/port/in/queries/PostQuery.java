package com.pjatk.project1.application.port.in.queries;

import com.pjatk.project1.domain.Post;
import com.pjatk.project1.domain.User;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PostQuery {
    List<Post> getPosts(Pageable pageable);
    List<Post> getPostsByName(String prefix, Pageable pageable);
    Optional<Post> getPostById(String id);
}
