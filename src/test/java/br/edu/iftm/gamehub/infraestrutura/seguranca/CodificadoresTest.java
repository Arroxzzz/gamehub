package br.edu.iftm.gamehub.infraestrutura.seguranca;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodificadoresTest {

    @Test
    void bcrypt_confere_senha_certa_e_recusa_errada() {
        CodificadorSenha codificador = new CodificadorBcrypt();
        String hash = codificador.codificar("segredo1");

        assertTrue(codificador.confere("segredo1", hash));
        assertFalse(codificador.confere("outra", hash));
    }

    @Test
    void argon2_confere_senha_certa_e_recusa_errada() {
        CodificadorSenha codificador = new CodificadorArgon2();
        String hash = codificador.codificar("segredo1");

        assertTrue(codificador.confere("segredo1", hash));
        assertFalse(codificador.confere("outra", hash));
    }

    @Test
    void hash_nao_eh_a_senha() {
        assertNotEquals("segredo1", new CodificadorBcrypt().codificar("segredo1"));
        assertNotEquals("segredo1", new CodificadorArgon2().codificar("segredo1"));
    }
}
