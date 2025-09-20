package com.example.blogapi.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="post_id")
    private Post post;

    @Column(columnDefinition = "TEXT")
    private String content;

    @ManyToOne
    @JoinColumn(name="author_id")
    private User author;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Comment(){}
    public Comment(Post post, String content, User author){
        this.post = post; this.content = content; this.author = author;
    }
    public Long getId(){ return id; }
    public void setId(Long id){ this.id = id; }
    public Post getPost(){ return post; }
    public void setPost(Post post){ this.post = post; }
    public String getContent(){ return content; }
    public void setContent(String content){ this.content = content; }
    public User getAuthor(){ return author; }
    public void setAuthor(User author){ this.author = author; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }
}
