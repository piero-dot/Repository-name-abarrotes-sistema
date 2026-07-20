package com.abarrotes.sistema.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final CsrfInterceptor csrfInterceptor;
    private final AuthInterceptor authInterceptor;
    private final AdminInterceptor adminInterceptor;

    public WebConfig(CsrfInterceptor csrfInterceptor, AuthInterceptor authInterceptor, AdminInterceptor adminInterceptor) {
        this.csrfInterceptor = csrfInterceptor;
        this.authInterceptor = authInterceptor;
        this.adminInterceptor = adminInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(csrfInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/error", "/actuator/health");
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/css/**", "/js/**", "/images/**", "/error", "/actuator/health");
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns(
                        "/usuarios/**",
                        "/reportes/**",
                        "/administracion/**",
                        "/productos/nuevo",
                        "/productos/editar/**",
                        "/productos/guardar",
                        "/productos/eliminar/**"
                );
    }
}
