package com.bookexchange.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.media.root:${user.home}/book-exchange/uploads}")
    private String mediaRoot;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Path.of(mediaRoot).toUri().toString(); // file:///...
        if (StringUtils.hasText(mediaRoot)) {
            registry.addResourceHandler("/media/**")
                    .addResourceLocations(location);
        }
    }
}
