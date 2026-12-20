package com.moabang.backend.domain.post;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class PostExpirationScheduler {

    private final PostRepository postRepository;

    @Scheduled (cron = "0 0 * * * *", zone ="Asia/Seoul")
    public void expireOverduePosts(){
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        int count = postRepository.expireOverduePosts(now);

        if(count >0){
            log.info("마감일 지난 게시글 : {}건", count);
        }
    }
    @EventListener(ApplicationReadyEvent.class)
    public void expireOnStartup(){
        expireOverduePosts();
    }

}
