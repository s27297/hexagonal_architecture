package com.pjatk.project1.application.port.in.queries;

import com.pjatk.project1.domain.User;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UsersQuery {
    List<User> getUsers(Pageable pageable);
    List<User> getUsersLogins(Pageable pageable);
    List<User> findByLoginPrefix(String prefix, Pageable pageable);
    Optional<User> getUserById(String id);
}
