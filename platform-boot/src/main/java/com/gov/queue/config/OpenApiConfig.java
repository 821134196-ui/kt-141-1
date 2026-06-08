package com.gov.queue.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("政务大厅排队叫号与预约中台 API")
                        .version("1.0.0")
                        .description("为政务服务/银行网点提供统一的取号、叫号、过号与预约能力")
                        .contact(new Contact().name("中台开发团队")));
    }
}
