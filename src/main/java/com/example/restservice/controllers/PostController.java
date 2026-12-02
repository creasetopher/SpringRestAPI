package com.example.restservice;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.restservice.models.Post;

@RestController
public class PostController {
    private static final String template = "Post #%s!";
    private final AtomicLong counter = new AtomicLong();

    @GetMapping("/post")
    public Post getPost(@RequestParam(defaultValue = "NaN") String name) {
        return new Post(counter.incrementAndGet());
    }
}