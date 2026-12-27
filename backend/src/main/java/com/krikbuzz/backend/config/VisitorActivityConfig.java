package com.krikbuzz.backend.config;

import com.krikbuzz.backend.service.VisitorActivityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class VisitorActivityConfig implements WebMvcConfigurer {

    private final VisitorActivityService visitorActivityService;

    public VisitorActivityConfig(
            VisitorActivityService visitorActivityService) {

        this.visitorActivityService = visitorActivityService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new HandlerInterceptor() {

                    @Override
                    public boolean preHandle(
                            HttpServletRequest request,
                            HttpServletResponse response,
                            Object handler) {

                        if (!"OPTIONS".equals(request.getMethod())) {
                            visitorActivityService.recordActivity();
                        }

                        return true;
                    }

                }).addPathPatterns("/api/**")
                .excludePathPatterns("/api/health", "/api/admin/**");
    }
}