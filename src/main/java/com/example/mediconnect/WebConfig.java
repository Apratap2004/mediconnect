package com.example.mediconnect;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RoleInterceptor("ADMIN")).addPathPatterns("/admin", "/admin/**");
        registry.addInterceptor(new RoleInterceptor("DOCTOR")).addPathPatterns("/doctor", "/doctor/**");
        registry.addInterceptor(new RoleInterceptor("PATIENT")).addPathPatterns(
                "/dashboard", "/appointments", "/appointments/**", "/records", "/records/**",
                "/feedback", "/feedback/**");
    }
}
