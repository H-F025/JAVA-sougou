package com.example.dockerapi.service;

import com.example.dockerapi.exception.ApiException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** パスワードのハッシュ化と確認 */
@Component
public class PasswordHasher {

    /** BCrypt が扱える長さ（半角なら72文字） */
    private static final int MAX_BYTES = 72;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /** 保存する前にハッシュ化する */
    public String hash(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "パスワードが長すぎます（半角72文字まで）");
        }
        return encoder.encode(password);
    }

    /** 入力されたパスワードが、保存したものと同じか */
    public boolean matches(String password, String passwordHash) {
        return encoder.matches(password, passwordHash);
    }
}
