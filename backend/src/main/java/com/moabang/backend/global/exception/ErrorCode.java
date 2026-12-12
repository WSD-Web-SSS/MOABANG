package com.moabang.backend.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "C001", "입력값이 올바르지 않습니다."),
    URL_NOT_FOUND(HttpStatus.NOT_FOUND, "C002", "요청하신 경로를 찾을 수 없습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C003", "서버 내부 오류가 발생했습니다."),

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "U001", "존재하지 않는 사용자입니다."),
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "CT001", "존재하지 않는 카테고리입니다."),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "P001", "존재하지 않는 게시글입니다."),
    ADMIN_ONLY_CATEGORY(HttpStatus.FORBIDDEN, "P002", "공지는 관리자만 작성·수정·삭제할 수 있습니다."),
    NOT_POST_OWNER(HttpStatus.FORBIDDEN, "P003", "본인이 작성한 게시글만 수정·삭제할 수 있습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}