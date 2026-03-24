package com.horstore.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadDir = Paths.get("project/src/main/resources/static/assets/images");
        String uploadPath = uploadDir.toFile().getAbsolutePath();

        // Đã sửa lại tiền tố 'file:' cho chuẩn Windows và thêm 'classpath:' làm fallback
        registry.addResourceHandler("/assets/images/**")
                .addResourceLocations("file:" + uploadPath + "/", "classpath:/static/assets/images/");
    }
}