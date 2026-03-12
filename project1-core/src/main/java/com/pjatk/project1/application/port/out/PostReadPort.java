package com.pjatk.project1.application.port.out;

import com.pjatk.project1.domain.Post;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PostReadPort {
    List<Post> getPosts(Pageable pageable);
    List<Post> getPostByNames(String name,Pageable pageable);
    Optional<Post> getPostById(String id);

}
