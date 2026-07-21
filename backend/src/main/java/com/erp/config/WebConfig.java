package com.erp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração do Spring Web MVC para registrar
 * o interceptador de Multitenancy.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final MultitenantInterceptor multitenantInterceptor;

    public WebConfig(MultitenantInterceptor multitenantInterceptor) {
        this.multitenantInterceptor = multitenantInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(multitenantInterceptor)
                .addPathPatterns("/api/**");
    }
}
