package com.hankki.app.member.config;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ProfileImageResourceConfig implements WebMvcConfigurer {
    private final String resourceLocation;

    public ProfileImageResourceConfig(
            @Value("${hankki.profile-upload-dir:${user.home}/hankki-uploads/profiles}") String directory) {
        String location = Paths.get(directory).toAbsolutePath().normalize().toUri().toString();
        this.resourceLocation = location.endsWith("/") ? location : location + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/profiles/**")
                .addResourceLocations(resourceLocation);
    }
}
