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
        String currentWorkingDir = System.getProperty("user.dir");

        // 1. Try the standard path first
        Path uploadDir = Paths.get(currentWorkingDir, "uploads", "images");

        // 2. If that folder doesn't exist, check the "double folder" structure
        if (!uploadDir.toFile().exists()) {
            uploadDir = Paths.get(currentWorkingDir, "horse-ecommerce", "uploads", "images");
        }

        // 3. If still not found, check if it's nested even deeper
        if (!uploadDir.toFile().exists()) {
            uploadDir = Paths.get(currentWorkingDir, "horse-ecommerce", "horse-ecommerce", "uploads", "images");
        }

        String uploadPath = uploadDir.toFile().getAbsolutePath().replace("\\", "/");

        System.out.println("TEAM DEBUG: Verified path is: " + uploadPath);
        System.out.println("DEBUG: Does folder exist? " + uploadDir.toFile().exists());

        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:///" + uploadPath + "/");
    }
}