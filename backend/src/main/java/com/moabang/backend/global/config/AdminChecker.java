package com.moabang.backend.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

// 설정값(app.admin-emails)에 있는 이메일이면 관리자
@Component
public class AdminChecker {

    private final Set<String> adminEmails;

    public AdminChecker(@Value("${app.admin-emails:}") String emails) {
        this.adminEmails = Arrays.stream(emails.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(email -> !email.isEmpty())
                .collect(Collectors.toSet());
    }

    public boolean isAdmin(String email) {
        return email != null && adminEmails.contains(email.toLowerCase());
    }
}