package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@ExtendWith(MockitoExtension.class)
class PhotoStorageTest {

    @Mock
    private S3Client s3Client;
    @Captor
    private ArgumentCaptor<PutObjectRequest> putRequest;
    @Captor
    private ArgumentCaptor<RequestBody> putBody;

    private PhotoStorage photoStorage;

    @BeforeEach
    void setUp() {
        photoStorage = new PhotoStorage(s3Client, "test-bucket");
    }

    @ParameterizedTest
    @CsvSource({"image/jpeg, jpg", "image/png, png", "image/webp, webp"})
    @DisplayName("保存：画像を S3 に送り、キーを返す")
    void save(String contentType, String extension) throws Exception {
        String key = photoStorage.save(1L, "data:" + contentType + ";base64,AQID");

        assertThat(key).startsWith("photos/1/").endsWith("." + extension);
        verify(s3Client).putObject(putRequest.capture(), putBody.capture());
        assertThat(putRequest.getValue().bucket()).isEqualTo("test-bucket");
        assertThat(putRequest.getValue().key()).isEqualTo(key);
        assertThat(putRequest.getValue().contentType()).isEqualTo(contentType);
        assertThat(putBody.getValue().contentStreamProvider().newStream().readAllBytes())
                .containsExactly(1, 2, 3); // AQID を元に戻したデータ
    }

    @ParameterizedTest
    @ValueSource(strings = {"data:image/gif;base64,AQID", "AQID", ""})
    @DisplayName("保存：JPEG・PNG・WebP 以外は 400 になり、S3 に送らない")
    void saveWithWrongType(String dataUrl) {
        assertThatThrownBy(() -> photoStorage.save(1L, dataUrl))
                .hasMessage("写真は JPEG・PNG・WebP で送ってください")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(s3Client);
    }

    @Test
    @DisplayName("保存：データが壊れている時は 400")
    void saveBrokenData() {
        assertThatThrownBy(() -> photoStorage.save(1L, "data:image/png;base64,***"))
                .hasMessage("写真のデータが正しくありません")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("保存：2MB を超える写真は 400 になり、S3 に送らない")
    void saveTooLargePhoto() {
        String base64 = Base64.getEncoder().encodeToString(new byte[2 * 1024 * 1024 + 1]);

        assertThatThrownBy(() -> photoStorage.save(1L, "data:image/png;base64," + base64))
                .hasMessage("写真のサイズが大きすぎます（1枚2MBまで）")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(s3Client);
    }

    @Test
    @DisplayName("読み込み：S3 の画像を DataURL に戻す")
    void load() {
        when(s3Client.getObjectAsBytes(
                GetObjectRequest.builder().bucket("test-bucket").key("photos/a.jpg").build()))
                .thenReturn(ResponseBytes.fromByteArray(
                        GetObjectResponse.builder().build(), new byte[] {1, 2, 3}));

        assertThat(photoStorage.load("photos/a.jpg")).isEqualTo("data:image/jpeg;base64,AQID");
    }

    @Test
    @DisplayName("読み込み：S3 に写真がない時は null")
    void loadMissingPhoto() {
        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class)))
                .thenThrow(NoSuchKeyException.builder().build());

        assertThat(photoStorage.load("photos/none.png")).isNull();
    }

    @Test
    @DisplayName("読み込み：通信エラーは null にせず、エラーにする")
    void loadWithConnectionError() {
        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class)))
                .thenThrow(SdkClientException.create("通信エラー"));

        assertThatThrownBy(() -> photoStorage.load("photos/a.png")).isInstanceOf(SdkClientException.class);
    }

    @Test
    @DisplayName("削除：DB の保存が確定してから消す。1枚失敗しても、残りは消す")
    void deleteAfterCommit() {
        when(s3Client.deleteObject(deleteRequest("photos/a.png"))).thenThrow(SdkClientException.create("通信エラー"));
        TransactionSynchronizationManager.initSynchronization(); // トランザクション中と同じ状態にする
        try {
            photoStorage.deleteAfterCommit(List.of("photos/a.png", "photos/b.png"));
            verify(s3Client, never()).deleteObject(any(DeleteObjectRequest.class));

            // 保存が確定した時に Spring が呼ぶ処理を、ここで呼ぶ
            TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
            verify(s3Client).deleteObject(deleteRequest("photos/b.png"));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    private DeleteObjectRequest deleteRequest(String key) {
        return DeleteObjectRequest.builder().bucket("test-bucket").key(key).build();
    }
}
