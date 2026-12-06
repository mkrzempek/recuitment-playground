package com.example.contentservice.application;

import com.example.contentservice.domain.Post;
import com.example.contentservice.domain.PostRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    @Mock
    private PostRepository postRepository;

    @Test
    void createsPost() {
        Post post = new Post("Title", "Body", "Author");
        when(postRepository.save(any(Post.class))).thenReturn(post);
        PostService service = new PostService(postRepository);

        Post created = service.create(post);

        assertThat(created.getTitle()).isEqualTo("Title");
        verify(postRepository).save(post);
    }

    @Test
    void updatesPost() {
        Post existing = new Post("Old", "Old body", "Author");
        Post changes = new Post("New", "New body", "Author");
        when(postRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(postRepository.save(any(Post.class))).thenReturn(existing);
        PostService service = new PostService(postRepository);

        Post updated = service.update(7L, changes);

        assertThat(updated.getTitle()).isEqualTo("New");
        assertThat(updated.getBody()).isEqualTo("New body");
    }
}
