package com.projeto_pi.Projeto.PI.config;

import com.projeto_pi.Projeto.PI.security.TermosPendentesInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TermosPendentesInterceptor termosPendentes;

    public WebConfig(TermosPendentesInterceptor termosPendentes) {
        this.termosPendentes = termosPendentes;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(termosPendentes)
                .addPathPatterns("/**")
                .excludePathPatterns("/auth/**", "/politica-privacidade", "/politica-privacidade/**", "/error");
    }
}
