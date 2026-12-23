package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class PhotoStorageTest {

    @TempDir
    private Path uploadDir;

    private PhotoStorage photoStorage;

    @BeforeEach
    void setUp() {
        photoStorage = new PhotoStorage(uploadDir.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"data:image/jpeg;base64,AQID", "data:image/png;base64,AQID", "data:image/webp;base64,AQID"})
    @DisplayName("保存した写真を読むと、同じデータに戻る")
    void saveAndLoad(String dataUrl) {
        String fileName = photoStorage.save(dataUrl);

        assertThat(uploadDir.resolve(fileName)).exists();
        assertThat(photoStorage.load(fileName)).isEqualTo(dataUrl);
    }

    @ParameterizedTest
    @ValueSource(strings = {"data:image/gif;base64,AQID", "AQID", ""})
    @DisplayName("JPEG・PNG・WebP 以外は 400")
    void saveWithWrongType(String dataUrl) {
        assertThatThrownBy(() -> photoStorage.save(dataUrl))
                .hasMessage("写真は JPEG・PNG・WebP で送ってください")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("データが壊れている時は 400")
    void saveBrokenData() {
        assertThatThrownBy(() -> photoStorage.save("data:image/png;base64,***"))
                .hasMessage("写真のデータが正しくありません")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("2MB を超える写真は 400")
    void saveTooLargePhoto() {
        String base64 = Base64.getEncoder().encodeToString(new byte[2 * 1024 * 1024 + 1]);

        assertThatThrownBy(() -> photoStorage.save("data:image/png;base64," + base64))
                .hasMessage("写真のサイズが大きすぎます（1枚2MBまで）")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("保存先のフォルダが作れない時は、そのままエラーになる")
    void saveWhenFolderCannotBeCreated() throws IOException {
        // 保存先と同じ名前のファイルを置いて、フォルダを作れなくする
        Path notFolder = Files.createFile(uploadDir.resolve("not-folder"));
        PhotoStorage storage = new PhotoStorage(notFolder.toString());

        assertThatThrownBy(() -> storage.save("data:image/png;base64,AQID"))
                .isInstanceOf(UncheckedIOException.class);
    }

    @Test
    @DisplayName("ファイルがない時は null")
    void loadMissingFile() {
        assertThat(photoStorage.load("none.png")).isNull();
    }

    @Test
    @DisplayName("ファイルは、DB の保存が確定してから消える")
    void deleteAfterCommit() {
        Path file = uploadDir.resolve(photoStorage.save("data:image/png;base64,AQID"));
        TransactionSynchronizationManager.initSynchronization(); // トランザクション中と同じ状態にする
        try {
            photoStorage.deleteAfterCommit(List.of(file.getFileName().toString()));
            assertThat(file).exists();

            // 保存が確定した時に Spring が呼ぶ処理を、ここで呼ぶ
            TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
            assertThat(file).doesNotExist();
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    @DisplayName("ファイルを消せない時も、エラーにせず続ける")
    void deleteFailed() throws IOException {
        // 中身のあるフォルダは消せないので、それを写真の代わりに渡す
        Path folder = Files.createDirectory(uploadDir.resolve("photo.png"));
        Files.createFile(folder.resolve("inside.png"));
        TransactionSynchronizationManager.initSynchronization(); // トランザクション中と同じ状態にする
        try {
            photoStorage.deleteAfterCommit(List.of("photo.png"));

            assertThatCode(() -> TransactionSynchronizationManager.getSynchronizations()
                    .forEach(TransactionSynchronization::afterCommit))
                    .doesNotThrowAnyException();
            assertThat(folder).exists();
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
