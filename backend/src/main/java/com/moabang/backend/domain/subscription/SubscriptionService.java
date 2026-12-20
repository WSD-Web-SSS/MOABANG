package com.moabang.backend.domain.subscription;

import com.moabang.backend.domain.category.Category;
import com.moabang.backend.domain.category.CategoryRepository;
import com.moabang.backend.domain.user.User;
import com.moabang.backend.domain.user.UserRepository;
import com.moabang.backend.global.exception.CustomException;
import com.moabang.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    // 카테고리 구독
    public void subscribe(String email, Long categoryId) {
        User user = getUser(email);
        Category category = getCategory(categoryId);

        if (subscriptionRepository.existsByUserAndCategory(user, category)) {
            return;
        }

        Subscription subscription = Subscription.builder()
                .user(user)
                .category(category)
                .build();

        subscriptionRepository.save(subscription);
    }

    // 카테고리 구독 취소
    public void unsubscribe(String email, Long categoryId) {
        User user = getUser(email);
        Category category = getCategory(categoryId);

        subscriptionRepository.findByUserAndCategory(user, category)
                .ifPresent(subscriptionRepository::delete);
    }

    // 내 구독 카테고리 ID 목록 조회
    @Transactional(readOnly = true)
    public List<Long> getSubscribedCategoryIds(String email) {
        User user = getUser(email);

        return subscriptionRepository.findAllByUser(user).stream()
                .map(subscription -> subscription.getCategory().getCategoryId())
                .toList();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    }

    private Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CustomException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}