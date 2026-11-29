package com.jakartaderoll.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/dashboard", "/campaigns/**", "/api/**")
                // la connexion à l'API doit rester accessible sans être connecté
                .excludePathPatterns("/api/auth/login");
    }
}
