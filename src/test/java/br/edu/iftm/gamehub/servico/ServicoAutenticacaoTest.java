package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import br.edu.iftm.gamehub.infraestrutura.seguranca.CodificadorSenha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoAutenticacaoTest {

    // DIP: o serviço só conhece a interface CodificadorSenha
    private static class CodificadorFalso implements CodificadorSenha {
        @Override
        public String codificar(String senha) {
            return "hash:" + senha;
        }

        @Override
        public boolean confere(String senha, String hash) {
            return hash.equals("hash:" + senha);
        }
    }

    private UsuarioRepositorioFalso usuarios;
    private ServicoAutenticacao servico;

    @BeforeEach
    void preparar() {
        usuarios = new UsuarioRepositorioFalso();
        servico = new ServicoAutenticacao(usuarios, new CodificadorFalso());
    }

    @Test
    void cadastrar_salva_com_hash() {
        Usuario usuario = servico.cadastrar("Ana", "ana@mail.com", "segredo1");

        assertEquals("hash:segredo1", usuario.getSenhaHash());
        assertTrue(usuarios.buscarPorEmail("ana@mail.com").isPresent());
    }

    @Test
    void cadastrar_email_repetido_falha() {
        servico.cadastrar("Ana", "ana@mail.com", "segredo1");

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar("Outra Ana", "ana@mail.com", "segredo2"));
        assertEquals("Já existe uma conta com este e-mail", erro.getMessage());
    }

    @Test
    void senha_curta_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar("Ana", "ana@mail.com", "12345"));
        assertEquals("A senha deve ter pelo menos 6 caracteres", erro.getMessage());
    }

    @Test
    void senha_longa_demais_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar("Ana", "ana@mail.com", "a".repeat(73)));
        assertEquals("A senha deve ter no máximo 72 caracteres", erro.getMessage());
    }

    @Test
    void autenticar_certo_e_errado() {
        servico.cadastrar("Ana", "ana@mail.com", "segredo1");

        assertTrue(servico.autenticar("ana@mail.com", "segredo1"));
        assertFalse(servico.autenticar("ana@mail.com", "errada"));
        assertFalse(servico.autenticar("naoexiste@mail.com", "segredo1"));
    }

    @Test
    void email_eh_normalizado() {
        servico.cadastrar("Ana", " Ana@Mail.com ", "segredo1");

        assertTrue(servico.autenticar("ana@mail.com", "segredo1"));
    }

    @Test
    void recuperar_troca_a_senha() {
        servico.cadastrar("Ana", "ana@mail.com", "segredo1");

        servico.recuperarCredenciais("ana@mail.com");

        assertFalse(servico.autenticar("ana@mail.com", "segredo1"));
    }

    @Test
    void recuperar_email_inexistente_nao_falha() {
        servico.recuperarCredenciais("ninguem@mail.com");
    }
}
