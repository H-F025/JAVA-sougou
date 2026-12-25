package com.example.dockerapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/** S3 とやり取りするための設定 */
@Configuration
public class S3Config {

    /** アクセスキーはコードに書かない。SDK が ~/.aws や IAM ロールから自動で探す */
    @Bean
    public S3Client s3Client(@Value("${app.s3-region}") String region) {
        return S3Client.builder().region(Region.of(region)).build();
    }
}
