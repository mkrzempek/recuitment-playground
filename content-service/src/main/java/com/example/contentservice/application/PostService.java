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
 * outside API adapters and entities. Write operations append aggregate events; read operations
 * return application PostView DTOs and history views.
 */
public class PostService {
    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional(readOnly = true)
    public List<PostView> findAll() {
        return postRepository.findAll().stream()
                .map(PostView::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PostView findById(Long id) {
        return PostView.from(loadById(id));
    }

    private Post loadById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + id));
    }

    @Transactional
    public PostView create(String title, String body, String author) {
        return PostView.from(postRepository.save(Post.createNew(title, body, author)));
    }

    @Transactional
    public PostView update(Long id, String title, String body, String author) {
        Post post = loadById(id);
        if (!post.update(title, body, author)) {
            return PostView.from(post);
        }
        return PostView.from(postRepository.save(post));
    }

    @Transactional
    public void delete(Long id) {
        Post post = loadById(id);
        postRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public List<PostHistoryView> findHistory(Long id) {
        List<PostHistoryView> history = postRepository.findHistory(id).stream()
                .map(PostHistoryView::from)
                .toList();
        if (history.isEmpty()) {
            throw new IllegalArgumentException("Post not found: " + id);
        }
        return history;
    }

}
