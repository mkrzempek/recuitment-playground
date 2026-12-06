package com.example.contentservice.domain;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for Post aggregates.
 *
 * Repositories abstract persistence so application logic remains expressed in
 * domain terms instead of SQL or JPA details.
 */
public interface PostRepository {
    List<Post> findAll();

    Optional<Post> findById(Long id);

    Post save(Post post);

    void delete(Post post);

    List<PostEvent> findHistory(Long postId);
}
