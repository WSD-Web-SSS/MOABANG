package com.moabang.backend.global.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

// 이모지(4바이트 문자)를 저장할 수 있도록 테이블 문자 설정을 utf8mb4로 맞춘다
@Slf4j
@Component
@RequiredArgsConstructor
public class CharsetInitializer implements ApplicationRunner {

    private static final List<String> TABLES = List.of("posts", "users", "category", "subscription");

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        for (String table : TABLES) {
            try {
                // utf8mb4가 아닌 문자 컬럼이 있는 테이블만 변환
                Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                                "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? " +
                                "AND CHARACTER_SET_NAME IS NOT NULL AND CHARACTER_SET_NAME <> 'utf8mb4'",
                        Integer.class, table);

                if (count != null && count > 0) {
                    jdbcTemplate.execute("ALTER TABLE " + table +
                            " CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                    log.info("{} 테이블을 utf8mb4로 변환했습니다.", table);
                }
            } catch (Exception e) {
                log.warn("{} 테이블 문자 설정 변환 실패: {}", table, e.getMessage());
            }
        }
    }
}