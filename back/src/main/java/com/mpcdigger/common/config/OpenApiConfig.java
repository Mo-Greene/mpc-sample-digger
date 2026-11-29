package com.mpcdigger.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 문서 기본 정보 설정.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mpcSampleDiggerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MPC Sample Digger API")
                        .version("v1")
                        .description("Akai MPC 리샘플링을 위한 YouTube 희귀 샘플 디깅, A-B 루프 관리 및 수집 REST API 문서입니다."));
    }
}
