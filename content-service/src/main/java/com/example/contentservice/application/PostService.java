package com.example.contentservice.application;

import com.example.contentservice.domain.Post;
import com.example.contentservice.domain.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
/**
 * Application service orchestrating post CRUD use cases.
 *
 * The application layer coordinates repository operations and keeps workflow logic
 * outside API adapters and entities.
 */
public class PostService {
    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional(readOnly = true)
    public List<Post> findAll() {
        return postRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + id));
    }

    @Transactional
    public Post create(Post post) {
        post.update(post.getTitle(), firstNonBlank(post.getBody(), post.getContent()), post.getAuthor());
        return postRepository.save(post);
    }

    @Transactional
    public Post update(Long id, Post changes) {
        Post post = findById(id);
        post.update(changes.getTitle(), firstNonBlank(changes.getBody(), changes.getContent()),
                changes.getAuthor());
        return postRepository.save(post);
    }

    @Transactional
    public void delete(Long id) {
        Post post = findById(id);
        postRepository.delete(post);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
