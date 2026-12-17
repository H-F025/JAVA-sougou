package com.example.dockerapi.exception;

import com.example.dockerapi.dto.common.ErrorResponse;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** すべてのエラーを { "message": "エラー内容" } の形にそろえる */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 想定外のエラー。詳細はログだけに出し、画面には返さない */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex) {
        log.error("想定外のエラー", ex);
        return ResponseEntity.internalServerError().body(new ErrorResponse("サーバーエラーが発生しました"));
    }

    /** Spring が出すエラーは、すべて最後にここを通る */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return super.handleExceptionInternal(ex, new ErrorResponse(toMessage(ex, status)), headers, status, request);
    }

    private String toMessage(Exception ex, HttpStatusCode status) {
        // リクエストボディの入力エラー
        if (ex instanceof MethodArgumentNotValidException e) {
            return e.getBindingResult().getFieldErrors().stream()
                    .map(this::toFieldMessage)
                    .sorted()
                    .collect(Collectors.joining("、"));
        }
        // パスやクエリの入力エラー
        if (ex instanceof HandlerMethodValidationException e) {
        return e.getParameterValidationResults().stream()
            .flatMap(result -> result.getResolvableErrors().stream()
                    .map(error -> error instanceof FieldError fieldError
                            ? toFieldMessage(fieldError)
                            : result.getMethodParameter().getParameterName()
                                    + ": " + error.getDefaultMessage()))
            .collect(Collectors.joining("、"));
        }
        if (ex instanceof ResponseStatusException e && e.getReason() != null) {
            return e.getReason();
        }
        if (status.isSameCodeAs(HttpStatus.BAD_REQUEST)) {
            return "入力内容が正しくありません";
        }
        if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
            return "見つかりません";
        }
        return status.is5xxServerError() ? "サーバーエラーが発生しました" : "リクエストが正しくありません";
    }

    private String toFieldMessage(FieldError error) {
        // 複数項目の組み合わせチェック（@AssertTrue）は、メッセージだけで意味が通じる
        if ("AssertTrue".equals(error.getCode())) {
            return error.getDefaultMessage();
        }
        return error.getField() + ": " + error.getDefaultMessage();
    }
}
