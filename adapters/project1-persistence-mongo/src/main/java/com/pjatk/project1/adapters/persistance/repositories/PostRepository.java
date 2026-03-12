package com.pjatk.project1.adapters.persistance.repositories;

import com.pjatk.project1.adapters.persistance.model.PostDocument;
import com.pjatk.project1.adapters.persistance.model.UserDocument;
import com.pjatk.project1.domain.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface PostRepository extends MongoRepository<PostDocument, String> {
    @Query(value = "{ 'nazwa': { $regex: ?0, $options: 'i' } }")
    List<PostDocument> findByNazwaPrefixRegex(String anchoredPrefixRegex, Pageable pageable);
}
