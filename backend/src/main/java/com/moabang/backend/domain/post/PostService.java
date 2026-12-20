package com.moabang.backend.domain.post;

import com.moabang.backend.domain.category.Category;
import com.moabang.backend.domain.category.CategoryRepository;
import com.moabang.backend.domain.post.dto.PostRequest;
import com.moabang.backend.domain.post.dto.PostResponse;
import com.moabang.backend.domain.post.dto.PostSearchRequest;
import com.moabang.backend.domain.subscription.Subscription;
import com.moabang.backend.domain.subscription.SubscriptionRepository;
import com.moabang.backend.domain.user.User;
import com.moabang.backend.domain.user.UserRepository;
import com.moabang.backend.global.exception.CustomException;
import com.moabang.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.moabang.backend.global.config.AdminChecker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final AdminChecker adminChecker;

    // 게시글 등록: 작성자 저장 + 공지는 관리자만
    public Long createPost(PostRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));
        checkCategoryPermission(category, email);

        Post post = Post.builder()
                .user(user)
                .title(request.getTitle())
                .content(request.getContent())
                .category(category)
                .imagePath(request.getImagePath())
                .deadline(request.getDeadline())
                .build();

        return postRepository.save(post).getId();
    }

    // 게시글 수정: 본인 글(또는 관리자)만, 공지로 옮기는 것도 관리자만
    public void updatePost(Long id, PostRequest request, String email) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.POST_NOT_FOUND));
        checkWritePermission(post, email);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));
        checkCategoryPermission(category, email);

        post.update(
                category,
                request.getTitle(),
                request.getContent(),
                request.getImagePath(),
                request.getDeadline()
        );
    }

    // 게시글 삭제: 본인 글(또는 관리자)만
    public void deletePost(Long id, String email) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.POST_NOT_FOUND));
        checkWritePermission(post, email);

        postRepository.delete(post);
    }


    // 전체 게시글 조회
    @Transactional(readOnly = true)
    public List<PostResponse> getPosts() {
        return postRepository.findAll().stream()
                .map(PostResponse::new)
                .toList();
    }

    // 게시글 상세 조회
    @Transactional(readOnly = true)
    public PostResponse getPost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.POST_NOT_FOUND));

        return new PostResponse(post);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getPosts(PostSearchRequest request) {
        LocalDateTime createdFrom = startOfDay(request.getCreatedForm());
        LocalDateTime deadlineFrom = startOfDay(request.getDeadlineForm());
        LocalDateTime deadlineTo = startOfNextDay(request.getDeadlineTo());

        if (isReversed(deadlineFrom, deadlineTo)) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        String keyword = (request.getKeyword() == null || request.getKeyword().isBlank())
                ? null
                : request.getKeyword().trim();
        List<Post> posts = postRepository.search(
                request.getCategoryId(), keyword,
                createdFrom, deadlineFrom, deadlineTo,
                toSort(request.getSort())
        );
        if ("deadline".equalsIgnoreCase(request.getSort())) {
            LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
            posts = posts.stream()
                    .sorted(deadlineOrder(now))
                    .toList();
        }
        return posts.stream()
                .map(PostResponse::new)
                .toList();
    }

    // 내 맞춤 피드 조회 (구독 중인 카테고리 게시글)
    @Transactional(readOnly = true)
    public List<PostResponse> getMyFeed(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        List<Category> subscribedCategories = subscriptionRepository.findAllByUser(user).stream()
                .map(Subscription::getCategory)
                .toList();

        if (subscribedCategories.isEmpty()) {
            return List.of();
        }

        return postRepository.findByCategoryInOrderByCreatedAtDescIdDesc(subscribedCategories).stream()
                .map(PostResponse::new)
                .toList();
    }

    // 관리자 전용 카테고리(공지)는 관리자만 쓸 수 있다
    private void checkCategoryPermission(Category category, String email) {
        if (category.isAdminOnly() && !adminChecker.isAdmin(email)) {
            throw new CustomException(ErrorCode.ADMIN_ONLY_CATEGORY);
        }
    }

    // 관리자는 모든 글, 일반 사용자는 공지가 아닌 본인 글만 수정·삭제할 수 있다
    private void checkWritePermission(Post post, String email) {
        if (adminChecker.isAdmin(email)) {
            return;
        }
        if (post.getCategory() != null && post.getCategory().isAdminOnly()) {
            throw new CustomException(ErrorCode.ADMIN_ONLY_CATEGORY);
        }
        if (post.getUser() == null || !post.getUser().getEmail().equals(email)) {
            throw new CustomException(ErrorCode.NOT_POST_OWNER);
        }
    }

    private LocalDateTime startOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private LocalDateTime startOfNextDay(LocalDate date) {
        return date == null ? null : date.plusDays(1).atStartOfDay();
    }

    private boolean isReversed(LocalDateTime from, LocalDateTime to) {
        return from != null && to != null && !from.isBefore(to);
    }

    private Sort toSort(String sort) {
        if ("deadline".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Order.asc("deadline").nullsLast(), Sort.Order.desc("id"));
        }
        return Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
    }

    private int deadlineGroup(Post post, LocalDateTime now) {
        if (post.getDeadline() == null) return 1;
        if (Boolean.TRUE.equals(post.getStatus()) || post.getDeadline().isBefore(now)) return 2;
        return 0;
    }

    private Comparator<Post> deadlineOrder(LocalDateTime now) {
        return (a, b) -> {
            int groupA = deadlineGroup(a, now);
            int groupB = deadlineGroup(b, now);
            if (groupA != groupB) return Integer.compare(groupA, groupB);
            if (groupA == 0) return a.getDeadline().compareTo(b.getDeadline());
            if (groupA == 2) return b.getDeadline().compareTo(a.getDeadline());
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        };
    }
}