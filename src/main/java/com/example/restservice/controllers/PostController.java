package com.example.restservice;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.example.restservice.models.Post;
import com.example.restservice.repositories.PostRepository;

@RestController
public class PostController {
    private final PostRepository postRepository;

    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @PostMapping("/post")
    public Post createPost(@RequestBody Post request) {
        Post post = new Post();
        post.setMessage(request.getMessage());
        return postRepository.save(post);
    }

    @GetMapping("/post")
    public List<Post> getPost() {
        return postRepository.findAll();
    }
}
