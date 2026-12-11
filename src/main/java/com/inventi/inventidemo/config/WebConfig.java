package com.inventi.inventidemo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.inventi.inventidemo.repository.UsuarioRepository;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final UsuarioRepository usuarioRepository;

    public WebConfig(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor(usuarioRepository))
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/logout", "/css/**", "/images/**",
                        "/favicon.ico", "/error");
    }
}