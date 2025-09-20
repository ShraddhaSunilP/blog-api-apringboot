package com.example.blogapi.controller;

import com.example.blogapi.model.Comment;
import com.example.blogapi.model.Post;
import com.example.blogapi.model.User;
import com.example.blogapi.repository.CommentRepository;
import com.example.blogapi.repository.PostRepository;
import com.example.blogapi.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentController(CommentRepository cr, PostRepository pr, UserRepository ur){
        this.commentRepository = cr;
        this.postRepository = pr;
        this.userRepository = ur;
    }

    @GetMapping
    public List<Comment> getComments(@RequestParam(required = false) Long post_id){
        if(post_id != null){
            return commentRepository.findByPostId(post_id);
        }
        return commentRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getComment(@PathVariable Long id){
        return commentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createComment(@RequestParam Long postId, @RequestBody Comment comment, Authentication auth){
        if(auth == null) return ResponseEntity.status(401).body("Unauthorized");
        Post post = postRepository.findById(postId).orElse(null);
        if(post == null) return ResponseEntity.badRequest().body("Post not found");
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        comment.setPost(post);
        comment.setAuthor(user);
        Comment saved = commentRepository.save(comment);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateComment(@PathVariable Long id, @RequestBody Comment updated, Authentication auth){
        if(auth == null) return ResponseEntity.status(401).body("Unauthorized");
        return commentRepository.findById(id).map(c -> {
            if(!c.getAuthor().getUsername().equals(auth.getName())) return ResponseEntity.status(403).body("Forbidden");
            c.setContent(updated.getContent());
            commentRepository.save(c);
            return ResponseEntity.ok(c);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, Authentication auth){
        if(auth == null) return ResponseEntity.status(401).body("Unauthorized");
        return commentRepository.findById(id).map(c -> {
            if(!c.getAuthor().getUsername().equals(auth.getName())) return ResponseEntity.status(403).body("Forbidden");
            commentRepository.delete(c);
            return ResponseEntity.ok("Deleted");
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
