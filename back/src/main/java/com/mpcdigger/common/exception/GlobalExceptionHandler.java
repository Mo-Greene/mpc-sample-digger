package com.mpcdigger.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handlePrecondition(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, String>> handleYoutubeApiError(RestClientResponseException e) {
        String body = e.getResponseBodyAsString();
        String msg = body.contains("API_KEY_INVALID")
                ? "YouTube API 키가 유효하지 않습니다. back/.env.dev의 YOUTUBE_API_KEY를 확인해 주세요."
                : body.contains("quotaExceeded")
                ? "오늘의 YouTube API 무료 할당량(10,000유닛)을 모두 사용했습니다."
                : "YouTube API 호출 오류 (" + e.getStatusCode().value() + ")";
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", msg));
    }
}
