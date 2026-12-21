package com.example.dockerapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/** Swagger 画面のタイトルと説明 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "飲食店リアルタイム空席確認アプリ API",
        version = "1.0.0",
        description = "エラーの時は、ステータスコードと { \"message\": \"エラー内容\" } を返す"))
public class OpenApiConfig {
}
