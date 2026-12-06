package br.edu.iftm.gamehub.infraestrutura.seguranca;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class CodificadorArgon2 implements CodificadorSenha {

    private final Argon2PasswordEncoder codificador = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    @Override
    public String codificar(String senha) {
        return codificador.encode(senha);
    }

    @Override
    public boolean confere(String senha, String hash) {
        return codificador.matches(senha, hash);
    }
}
