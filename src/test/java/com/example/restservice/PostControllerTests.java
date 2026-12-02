package com.example.restservice;

import java.util.List;

import com.example.restservice.models.Post;
import com.example.restservice.repositories.PostRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostControllerTests {

    @Mock
    PostRepository posts;

    @InjectMocks
    PostController controller;

    @Test
    void createPostSavesMessageAndReturnsRepositoryResult() {
        Post request = new Post();
        request.setMessage("Hello JPA");
        Post saved = new Post();
        saved.setMessage("Hello JPA");
        when(posts.save(any(Post.class))).thenReturn(saved);

        assertThat(controller.createPost(request)).isSameAs(saved);

        ArgumentCaptor<Post> captured = ArgumentCaptor.forClass(Post.class);
        verify(posts).save(captured.capture());
        assertThat(captured.getValue().getMessage()).isEqualTo("Hello JPA");
        assertThat(captured.getValue().getId()).isNull();
    }

    @Test
    void getPostReturnsAllRepositoryPosts() {
        Post first = new Post();
        first.setMessage("First");
        Post second = new Post();
        second.setMessage("Second");
        when(posts.findAll()).thenReturn(List.of(first, second));

        assertThat(controller.getPost()).containsExactly(first, second);
        verify(posts).findAll();
    }

    @Test
    void getPostReturnsEmptyListWhenNoPostsExist() {
        when(posts.findAll()).thenReturn(List.of());

        assertThat(controller.getPost()).isEmpty();
        verify(posts).findAll();
    }
}
