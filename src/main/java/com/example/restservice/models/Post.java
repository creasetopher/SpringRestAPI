package com.example.restservice.models;

public class Post {
    private final long id;
    public final String message;

    public Post(long id) {
        this.id = id;
        this.message = String.format("Post #%s!", id);
    }
}