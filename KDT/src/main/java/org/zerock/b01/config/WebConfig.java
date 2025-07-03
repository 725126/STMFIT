package org.zerock.b01.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    // "C:\\upload"(실제 저장 경로)에 저장된 이미지를
    // "/upload/post/img"(URL로 반환될 경로)에서 조회 가능하도록 함
    @Value("${org.zerock.upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/post/img/**")
                .addResourceLocations("file:///" + uploadPath + "/");
    }
}
