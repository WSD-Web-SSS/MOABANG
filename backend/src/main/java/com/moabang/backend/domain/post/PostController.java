package com.moabang.backend.domain.post;

import com.moabang.backend.domain.post.dto.PostRequest;
import com.moabang.backend.domain.post.dto.PostResponse;
import com.moabang.backend.domain.post.dto.PostSearchRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<Long> createPost(@Valid @RequestBody PostRequest request,
                                           Authentication authentication) {
        Long postId = postService.createPost(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(postId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostRequest request,
            Authentication authentication) {

        postService.updatePost(id, request, authentication.getName());

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id, Authentication authentication) {
        postService.deletePost(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }



    @GetMapping("/feed")
    public ResponseEntity<List<PostResponse>> getMyFeed(Authentication authentication) {
        return ResponseEntity.ok(postService.getMyFeed(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPost(id));
    }

    @GetMapping
    public ResponseEntity<List<PostResponse>> getPosts(
            @ParameterObject @ModelAttribute PostSearchRequest request) {
        return ResponseEntity.ok(postService.getPosts(request));
    }
}