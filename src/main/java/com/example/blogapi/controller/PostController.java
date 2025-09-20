package com.example.blogapi.controller;

import com.example.blogapi.model.Post;
import com.example.blogapi.model.User;
import com.example.blogapi.repository.PostRepository;
import com.example.blogapi.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostController(PostRepository pr, UserRepository ur){
        this.postRepository = pr;
        this.userRepository = ur;
    }

    @GetMapping
    public List<Post> getAll(){ return postRepository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPost(@PathVariable Long id){
        return postRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Post post, Authentication auth){
        if(auth == null) return ResponseEntity.status(401).body("Unauthorized");
        String username = auth.getName();
        User u = userRepository.findByUsername(username).orElse(null);
        post.setAuthor(u);
        Post saved = postRepository.save(post);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(@PathVariable Long id, @RequestBody Post updated, Authentication auth){
        if(auth == null) return ResponseEntity.status(401).body("Unauthorized");
        return postRepository.findById(id).map(p -> {
            if(!p.getAuthor().getUsername().equals(auth.getName())) return ResponseEntity.status(403).body("Forbidden");
            p.setTitle(updated.getTitle());
            p.setContent(updated.getContent());
            p.setUpdatedAt(java.time.LocalDateTime.now());
            postRepository.save(p);
            return ResponseEntity.ok(p);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id, Authentication auth){
        if(auth == null) return ResponseEntity.status(401).body("Unauthorized");
        return postRepository.findById(id).map(p -> {
            if(!p.getAuthor().getUsername().equals(auth.getName())) return ResponseEntity.status(403).body("Forbidden");
            postRepository.delete(p);
            return ResponseEntity.ok("Deleted");
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
