package com.moabang.backend.domain.subscription;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Subscription", description = "카테고리 구독 API")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @Operation(summary = "카테고리 구독")
    @PostMapping("/categories/{categoryId}/subscribe")
    public ResponseEntity<Void> subscribe(
            Authentication authentication,
            @PathVariable Long categoryId) {
        subscriptionService.subscribe(authentication.getName(), categoryId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "카테고리 구독 취소")
    @DeleteMapping("/categories/{categoryId}/subscribe")
    public ResponseEntity<Void> unsubscribe(
            Authentication authentication,
            @PathVariable Long categoryId) {
        subscriptionService.unsubscribe(authentication.getName(), categoryId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "내 구독 카테고리 ID 목록 조회")
    @GetMapping("/subscriptions")
    public ResponseEntity<List<Long>> getMySubscriptions(Authentication authentication) {
        return ResponseEntity.ok(subscriptionService.getSubscribedCategoryIds(authentication.getName()));
    }
}