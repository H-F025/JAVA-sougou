package com.example.dockerapi.exception;

import com.example.dockerapi.dto.common.ErrorResponse;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.dao.DuplicateKeyException;

/** すべての Controller のエラーを受け取り、message の形にして返す */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /** 自分で投げたエラー（401・404 など） */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(new ErrorResponse(e.getMessage()));
    }

    /** 想定していないエラー。くわしい内容はログにだけ出す */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        logger.error("想定外のエラー", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("サーバーエラーが発生しました"));
    }

    /** 入力チェック（@Valid）のエラー。複数ある時は「 / 」でつなぐ */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = e.getBindingResult().getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .sorted()
                .collect(Collectors.joining(" / "));
        return new ResponseEntity<>(new ErrorResponse(message), headers, status);
    }

    /** Spring が出すそのほかのエラー（JSON の書き間違い、存在しない URL など） */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = switch (status.value()) {
            case 400 -> "入力内容が正しくありません";
            case 404 -> "見つかりません";
            case 405 -> "このメソッドは使えません";
            default -> "エラーが発生しました";
        };
        return new ResponseEntity<>(new ErrorResponse(message), headers, status);
    }

    /** 同じメールアドレスの登録が同時に来て、DB の UNIQUE で止まった時 */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKey(DuplicateKeyException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("このメールアドレスはすでに登録されています"));
    }
}