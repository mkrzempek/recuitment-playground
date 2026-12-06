package com.example.contentservice.domain;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository abstraction for Post aggregates.
 *
 * Repositories abstract persistence so application logic remains expressed in
 * domain terms instead of SQL or JPA details.
 */
public interface PostRepository extends JpaRepository<Post, Long> {
}
