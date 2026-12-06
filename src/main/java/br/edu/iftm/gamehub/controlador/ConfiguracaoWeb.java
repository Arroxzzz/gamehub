package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.servico.ServicoAutenticacao;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ConfiguracaoWeb implements WebMvcConfigurer {

    private final ServicoAutenticacao servico;

    public ConfiguracaoWeb(ServicoAutenticacao servico) {
        this.servico = servico;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(new InterceptadorLogin(servico))
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/cadastro", "/recuperar", "/css/**", "/error");
    }
}
