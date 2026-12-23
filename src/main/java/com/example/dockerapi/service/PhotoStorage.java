package com.example.dockerapi.service;

import com.example.dockerapi.exception.ApiException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** 写真のファイル保存。DataURL（data:image/jpeg;base64,...）とファイルを変換する */
@Component
public class PhotoStorage {

    private static final Logger log = LoggerFactory.getLogger(PhotoStorage.class);

    /** 1枚の上限（2MB） */
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    /** DataURL の先頭と、保存する時の拡張子 */
    private static final Map<String, String> EXTENSIONS = Map.of(
            "data:image/jpeg;base64", "jpg",
            "data:image/png;base64", "png",
            "data:image/webp;base64", "webp");

    private final Path uploadDir;

    public PhotoStorage(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir);
    }

    /** DataURL をファイルに保存して、ファイル名を返す */
    public String save(String dataUrl) {
        String[] parts = dataUrl == null ? new String[0] : dataUrl.split(",", 2);
        String extension = parts.length == 2 ? EXTENSIONS.get(parts[0]) : null;
        if (extension == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "写真は JPEG・PNG・WebP で送ってください");
        }
        byte[] bytes = decode(parts[1]);
        if (bytes.length > MAX_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "写真のサイズが大きすぎます（1枚2MBまで）");
        }
        // ファイル名はこちらで決める（送られた名前は使わない）
        String fileName = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(uploadDir);
            Files.write(uploadDir.resolve(fileName), bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return fileName;
    }

    /** ファイルを読んで DataURL に戻す。ファイルがなければ null */
    public String load(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1);
        String type = extension.equals("jpg") ? "jpeg" : extension;
        try {
            byte[] bytes = Files.readAllBytes(uploadDir.resolve(fileName));
            return "data:image/" + type + ";base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            log.warn("写真を読み込めません: {}", fileName);
            return null;
        }
    }

    /** DB の保存が確定してからファイルを消す（途中で失敗した時に、写真だけ消えるのを防ぐ） */
    public void deleteAfterCommit(List<String> fileNames) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                fileNames.forEach(PhotoStorage.this::delete);
            }
        });
    }

    private void delete(String fileName) {
        try {
            Files.deleteIfExists(uploadDir.resolve(fileName));
        } catch (IOException e) {
            log.warn("写真を消せません: {}", fileName);
        }
    }

    private byte[] decode(String base64) {
        try {
            return Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "写真のデータが正しくありません");
        }
    }
}
