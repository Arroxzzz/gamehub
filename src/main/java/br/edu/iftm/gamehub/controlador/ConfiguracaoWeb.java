package br.edu.iftm.gamehub.controlador;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ConfiguracaoWeb implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(new InterceptadorLogin())
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/cadastro", "/recuperar", "/css/**", "/error");
    }
}
