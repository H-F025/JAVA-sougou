package com.example.dockerapi.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.dao.DuplicateKeyException;

/** どのエラーでも { "message": "エラー内容" } の形で返ることを確認する */
// 本物の Controller は読み込まず、テスト用の Controller だけで試す
@WebMvcTest(GlobalExceptionHandlerTest.TestController.class)
// テストクラスの中に書いた Controller は、Spring の自動の読み込みから外れる。
// そのため @Import で読み込む（消すとテスト用の URL が見つからず、テストが落ちる）
@Import(GlobalExceptionHandlerTest.TestController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    /** わざとエラーを起こすための、テスト専用の Controller */
    @RestController
    static class TestController {

        @GetMapping("/test/api-exception")
        void apiException() {
            throw new ApiException(HttpStatus.CONFLICT, "このメールアドレスは登録済みです");
        }

        @GetMapping("/test/unexpected")
        void unexpected() {
            throw new IllegalStateException("画面に出してはいけない内容");
        }

        @GetMapping("/test/duplicate-key")
        void duplicateKey() {
            throw new DuplicateKeyException("UNIQUE 制約違反");
        }

        @PostMapping("/test/body")
        void body(@Valid @RequestBody TestRequest request) {}

        @GetMapping("/test/param")
        void param(@RequestParam @Min(1) Integer radius) {}
    }

    /** 入力チェックを試すための、テスト専用のデータ */
    record TestRequest(
            @NotBlank(message = "名前は必須です") String name,
            @NotBlank(message = "メールアドレスは必須です") String email) {}

    @Test
    @DisplayName("ApiException：指定したステータスとメッセージが返る")
    void returnsStatusAndMessageOfApiException() throws Exception {
        mockMvc.perform(get("/test/api-exception"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("このメールアドレスは登録済みです"));
    }

    @Test
    @DisplayName("想定外のエラー：500 になり、くわしい内容は返さない")
    void hidesDetailOfUnexpectedException() throws Exception {
        mockMvc.perform(get("/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
        {"message": "サーバーエラーが発生しました"}
        """, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("入力チェック：エラーが1つなら、そのメッセージが返る")
    void returnsValidationMessage() throws Exception {
        mockMvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "email": "a@example.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("名前は必須です"));
    }

    @Test
    @DisplayName("入力チェック：エラーが複数なら「 / 」でつないで返る")
    void joinsValidationMessages() throws Exception {
        mockMvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "email": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("メールアドレスは必須です / 名前は必須です"));
    }

    @Test
    @DisplayName("400：JSON の書き間違い")
    void returnsBadRequestForBrokenJson() throws Exception {
        mockMvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("入力内容が正しくありません"));
    }

    @Test
    @DisplayName("400：URL の ? の後ろの値が入力チェックに合わない")
    void returnsBadRequestForInvalidParam() throws Exception {
        mockMvc.perform(get("/test/param").param("radius", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("入力内容が正しくありません"));
    }

    @Test
    @DisplayName("404：存在しない URL")
    void returnsNotFoundForUnknownUrl() throws Exception {
        mockMvc.perform(get("/api/none"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("見つかりません"));
    }

    @Test
    @DisplayName("405：使えないメソッド")
    void returnsMethodNotAllowed() throws Exception {
        mockMvc.perform(post("/test/api-exception"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message").value("このメソッドは使えません"));
    }

    @Test
    @DisplayName("そのほか：JSON 以外で送ると 415 になる")
    void returnsDefaultMessageForOtherStatus() throws Exception {
        mockMvc.perform(post("/test/body")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").value("エラーが発生しました"));
    }

    @Test
    @DisplayName("DB の UNIQUE で止まった時：500 になり、登録済みと伝える")
    void returnsMessageForDuplicateKey() throws Exception {
        mockMvc.perform(get("/test/duplicate-key"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("このメールアドレスはすでに登録されています"));
    }
}