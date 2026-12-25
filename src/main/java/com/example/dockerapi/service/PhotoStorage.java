package com.example.dockerapi.service;

import com.example.dockerapi.exception.ApiException;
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
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/** 写真を S3 に保存する。DataURL（data:image/jpeg;base64,...）と S3 の画像を変換する */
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

    private final S3Client s3Client;
    private final String bucket;

    public PhotoStorage(S3Client s3Client, @Value("${app.s3-bucket}") String bucket) {
        this.s3Client = s3Client;
        this.bucket = bucket;
    }

    /** DataURL を S3 に保存して、キー（photos/店舗ID/xxxx.jpg）を返す */
    public String save(Long shopId, String dataUrl) {
        String[] parts = dataUrl == null ? new String[0] : dataUrl.split(",", 2);
        String extension = parts.length == 2 ? EXTENSIONS.get(parts[0]) : null;
        if (extension == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "写真は JPEG・PNG・WebP で送ってください");
        }
        byte[] bytes = decode(parts[1]);
        if (bytes.length > MAX_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "写真のサイズが大きすぎます（1枚2MBまで）");
        }
        // 名前はこちらで決める（送られた名前は使わない）
        String key = "photos/" + shopId + "/" + UUID.randomUUID() + "." + extension;
        s3Client.putObject(
                // どのバケットに、なんという名前で、なんの種類か、buildで送り状を完成
                PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType(key)).build(),
                RequestBody.fromBytes(bytes));
        return key;
    }

    /** S3 から読んで DataURL に戻す。写真がなければ null。通信エラーなどは 500 にする */
    public String load(String key) {
        try {
            byte[] bytes = s3Client.getObjectAsBytes(
                    GetObjectRequest.builder().bucket(bucket).key(key).build()).asByteArray();
            return "data:" + contentType(key) + ";base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (NoSuchKeyException e) {
            log.warn("写真が S3 にありません: {}", key);
            return null;
        }
    }

    /** DB の保存が確定してから S3 の写真を消す（途中で失敗した時に、写真だけ消えるのを防ぐ） */
    public void deleteAfterCommit(List<String> keys) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                keys.forEach(PhotoStorage.this::delete);
            }
        });
    }

    private void delete(String key) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (SdkException e) {
            // DB の更新は終わっているので、エラーにせずログにだけ出す
            log.warn("S3 の写真を消せません: {}", key, e);
        }
    }

    /** 拡張子から画像の種類を決める（jpg → image/jpeg） */
    private String contentType(String key) {
        String extension = key.substring(key.lastIndexOf('.') + 1);
        return "image/" + (extension.equals("jpg") ? "jpeg" : extension);
    }

    private byte[] decode(String base64) {
        try {
            return Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "写真のデータが正しくありません");
        }
    }
}
