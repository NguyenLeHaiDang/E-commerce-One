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
        Path uploadDir = Paths.get("uploads/images");

        // Ép đường dẫn Windows (D:\...) thành đường dẫn Web chuẩn (D:/...)
        String uploadPath = uploadDir.toFile().getAbsolutePath().replace("\\", "/");

        // Cấu hình chuẩn 100% cho môi trường Windows (thêm đủ 3 dấu gạch chéo file:///)
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:///" + uploadPath + "/");
    }
}