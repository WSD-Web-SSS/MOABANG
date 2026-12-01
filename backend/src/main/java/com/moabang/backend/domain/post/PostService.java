package com.moabang.backend.domain.post;

import com.moabang.backend.domain.post.dto.PostRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.moabang.backend.domain.post.dto.PostResponse;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {

    private final PostRepository postRepository;

    public Long createPost(PostRequest request) {
        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .createdAt(java.time.LocalDateTime.now())
                .build();

        return postRepository.save(post).getId();
    }

    public void updatePost(Long id, PostRequest request) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        post.update(request.getTitle(), request.getContent());
    }

    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        postRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getPosts() {
        return postRepository.findAll().stream()
                .map(PostResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public PostResponse getPost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));
        return new PostResponse(post);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getPosts(String keyword) {
        List<Post> posts;

        if (keyword == null || keyword.isBlank()) {
            posts = postRepository.findAll();                       // 검색어 없으면 전체 목록
        } else {
            posts = postRepository.findByTitleContaining(keyword);  // 제목에 검색어가 포함된 글
        }

        return posts.stream()
                .map(PostResponse::new)
                .toList();
    }
}