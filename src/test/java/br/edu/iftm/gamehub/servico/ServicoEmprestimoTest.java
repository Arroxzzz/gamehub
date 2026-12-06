package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.falso.ContatoRepositorioFalso;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.falso.JogoRepositorioFalso;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoEmprestimoTest {

    private ItemColecaoRepositorioFalso itens;
    private ServicoEmprestimo servico;
    private Usuario usuario;
    private Jogo jogo;
    private ItemFisico fisico;
    private Contato contato;

    @BeforeEach
    void preparar() {
        itens = new ItemColecaoRepositorioFalso();
        servico = new ServicoEmprestimo(itens, new ContatoRepositorioFalso());
        usuario = new Usuario("Ana", "ana@email.com", "hash");
        new UsuarioRepositorioFalso().salvar(usuario);
        jogo = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");
        new JogoRepositorioFalso().salvar(jogo);
        fisico = new ItemFisico(usuario, jogo, Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null);
        itens.salvar(fisico);
        contato = servico.cadastrarContato("Carlos", "9999-0000");
    }

    private LocalDate amanha() {
        return LocalDate.now().plusDays(1);
    }

    @Test
    void emprestar_item_fisico() {
        servico.emprestar(fisico.getId(), contato.getId(), amanha());

        assertNotNull(fisico.getEmprestimoAtivo());
        assertEquals(contato, fisico.getEmprestimoAtivo().getContato());
    }

    @Test
    void emprestar_item_digital_falha() {
        ItemDigital digital = new ItemDigital(usuario, jogo, Plataforma.PC_STEAM,
                StatusProgresso.QUERO_JOGAR, null, "Steam");
        itens.salvar(digital);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.emprestar(digital.getId(), contato.getId(), amanha()));

        assertEquals("Jogos em formato digital não admitem empréstimo físico", erro.getMessage());
    }

    @Test
    void emprestar_duas_vezes_falha() {
        servico.emprestar(fisico.getId(), contato.getId(), amanha());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.emprestar(fisico.getId(), contato.getId(), amanha()));

        assertEquals("Este item já está emprestado", erro.getMessage());
    }

    @Test
    void emprestar_contato_inexistente_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.emprestar(fisico.getId(), 99L, amanha()));

        assertEquals("Informe o nome do contato", erro.getMessage());
    }

    @Test
    void emprestar_item_inexistente_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.emprestar(99L, contato.getId(), amanha()));

        assertEquals("Item não encontrado", erro.getMessage());
    }

    @Test
    void devolver_registra_devolucao() {
        servico.emprestar(fisico.getId(), contato.getId(), amanha());

        servico.devolver(fisico.getId(), LocalDate.now());

        assertNull(fisico.getEmprestimoAtivo());
        assertTrue(fisico.estaDisponivelParaEmprestimo());
    }

    @Test
    void cadastrarContato_sem_nome_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrarContato(" ", "9999-0000"));

        assertEquals("Informe o nome do contato", erro.getMessage());
    }

    @Test
    void contatosUsados_sem_repeticao() {
        servico.emprestar(fisico.getId(), contato.getId(), amanha());
        servico.devolver(fisico.getId(), LocalDate.now());
        servico.emprestar(fisico.getId(), contato.getId(), amanha());

        List<Contato> usados = servico.contatosUsados(usuario.getId());

        assertEquals(1, usados.size());
        assertEquals("Carlos", usados.get(0).getNome());
    }
}
