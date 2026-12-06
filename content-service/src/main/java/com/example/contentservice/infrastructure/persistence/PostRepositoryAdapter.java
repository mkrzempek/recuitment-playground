package com.example.contentservice.infrastructure.persistence;

import com.example.contentservice.domain.Post;
import com.example.contentservice.domain.PostRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class PostRepositoryAdapter implements PostRepository {
    private final SpringDataPostJpaRepository repository;

    PostRepositoryAdapter(SpringDataPostJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Post> findAll() {
        return repository.findAll().stream()
                .map(PostRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public Optional<Post> findById(Long id) {
        return repository.findById(id).map(PostRepositoryAdapter::toDomain);
    }

    @Override
    public Post save(Post post) {
        return toDomain(repository.save(toEntity(post)));
    }

    @Override
    public void delete(Post post) {
        repository.delete(toEntity(post));
    }

    private static Post toDomain(PostJpaEntity entity) {
        return Post.rehydrate(
                entity.getId(),
                entity.getTitle(),
                entity.getBody(),
                entity.getAuthor(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private static PostJpaEntity toEntity(Post post) {
        return new PostJpaEntity(
                post.getId(),
                post.getTitle(),
                post.getBody(),
                post.getAuthor(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
