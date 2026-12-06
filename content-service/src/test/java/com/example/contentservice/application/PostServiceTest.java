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
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    @Mock
    private PostRepository postRepository;

    @Test
    void createsPost() {
        Post post = Post.createNew("Title", "Body", "Author");
        post.assignId(1L);
        when(postRepository.save(any(Post.class))).thenReturn(post);
        PostService service = new PostService(postRepository);

        PostView created = service.create("Title", "Body", "Author");

        assertThat(created.title()).isEqualTo("Title");
        verify(postRepository).save(argThat(saved ->
                saved.getTitle().equals("Title")
                        && saved.getBody().equals("Body")
                        && saved.getAuthor().equals("Author")));
    }

    @Test
    void updatesPost() {
        Post existing = Post.createNew("Old", "Old body", "Author");
        existing.assignId(7L);
        existing.clearUncommittedEvents();
        when(postRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(postRepository.save(any(Post.class))).thenReturn(existing);
        PostService service = new PostService(postRepository);

        PostView updated = service.update(7L, "New", "New body", "Author");

        assertThat(updated.title()).isEqualTo("New");
        assertThat(updated.body()).isEqualTo("New body");
    }
}
