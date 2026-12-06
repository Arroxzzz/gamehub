package br.edu.iftm.gamehub.infraestrutura.seguranca;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class CodificadorBcrypt implements CodificadorSenha {

    private final BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();

    @Override
    public String codificar(String senha) {
        return codificador.encode(senha);
    }

    @Override
    public boolean confere(String senha, String hash) {
        return codificador.matches(senha, hash);
    }
}
