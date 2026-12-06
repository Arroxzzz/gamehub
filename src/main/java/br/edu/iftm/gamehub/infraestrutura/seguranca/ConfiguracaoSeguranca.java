package br.edu.iftm.gamehub.infraestrutura.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracaoSeguranca {

    // P6 (Variações Protegidas): a troca de algoritmo é só aqui (CodificadorArgon2)
    @Bean
    public CodificadorSenha codificadorSenha() {
        return new CodificadorBcrypt();
    }
}
