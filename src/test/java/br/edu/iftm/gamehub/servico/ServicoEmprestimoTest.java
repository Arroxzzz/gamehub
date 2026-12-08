package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusEmprestimo;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.falso.ContatoRepositorioFalso;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.falso.JogoRepositorioFalso;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoEmprestimoTest {

    private ItemColecaoRepositorioFalso itens;
    private ContatoRepositorioFalso contatos;
    private ServicoEmprestimo servico;
    private Usuario usuario;
    private Jogo jogo;
    private ItemFisico fisico;
    private Contato contato;

    @BeforeEach
    void preparar() {
        itens = new ItemColecaoRepositorioFalso();
        contatos = new ContatoRepositorioFalso();
        servico = new ServicoEmprestimo(itens, contatos);
        usuario = new Usuario("Ana", "ana@email.com", "hash");
        new UsuarioRepositorioFalso().salvar(usuario);
        jogo = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");
        new JogoRepositorioFalso().salvar(jogo);
        fisico = new ItemFisico(usuario, jogo, Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null);
        itens.salvar(fisico);
        // M3: o contato só vale para o dono depois de ter sido usado por ele
        servico.emprestarParaContatoNovo(fisico.getId(), "Carlos", "9999-0000", amanha());
        contato = fisico.getEmprestimoAtivo().getContato();
        servico.devolver(fisico.getId(), LocalDate.now());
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
    void emprestar_para_contato_de_outro_usuario_falha() {
        Contato deOutro = new Contato("Estranho", "1111-1111");
        contatos.salvar(deOutro);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.emprestar(fisico.getId(), deOutro.getId(), amanha()));

        assertEquals("Informe o nome do contato", erro.getMessage());
    }

    @Test
    void emprestarParaContatoNovo_salva_contato_e_empresta() {
        servico.emprestarParaContatoNovo(fisico.getId(), "Marta", "8888-0000", amanha());

        assertEquals("Marta", fisico.getEmprestimoAtivo().getContato().getNome());
        assertNotNull(fisico.getEmprestimoAtivo().getContato().getId());
    }

    @Test
    void emprestarParaContatoNovo_com_data_de_hoje_nao_salva_contato() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.emprestarParaContatoNovo(fisico.getId(), "Marta", "8888-0000", LocalDate.now()));

        assertEquals("A data de previsão para devolução deve ser posterior à data do empréstimo",
                erro.getMessage());
        assertEquals(1, contatos.quantidade()); // só o Carlos do preparar()
    }

    @Test
    void emprestarParaContatoNovo_sem_nome_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.emprestarParaContatoNovo(fisico.getId(), " ", "8888-0000", amanha()));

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

    @Test
    void painel_separa_emprestados_agora_do_historico() {
        servico.emprestar(fisico.getId(), contato.getId(), amanha());

        PainelEmprestimos painel = servico.montarPainel(usuario.getId());

        assertEquals(1, painel.getEmprestadosAgora().size());
        assertEquals(2, painel.getHistorico().size()); // o devolvido do preparar() e o de agora
        assertEquals(1, painel.getQuantidadeDevolvidos());
        assertEquals(0, painel.getQuantidadeAtrasados());
        assertEquals(fisico, painel.getEmprestadosAgora().get(0).getItem());
    }

    @Test
    void painel_marca_atraso_e_mostra_atrasados_primeiro() {
        ItemFisico outro = new ItemFisico(usuario, jogo, Plataforma.PLAYSTATION_5, StatusProgresso.JOGANDO, null);
        itens.salvar(outro);
        servico.emprestar(fisico.getId(), contato.getId(), LocalDate.now().plusDays(5));
        servico.emprestar(outro.getId(), contato.getId(), LocalDate.now().plusDays(10));
        // Simula o prazo vencido: a regra FE02 não deixa emprestar com data no passado
        ReflectionTestUtils.setField(outro.getEmprestimoAtivo(), "dataPrevistaDevolucao", LocalDate.now().minusDays(1));

        PainelEmprestimos painel = servico.montarPainel(usuario.getId());

        assertEquals(1, painel.getQuantidadeAtrasados());
        assertEquals(outro, painel.getEmprestadosAgora().get(0).getItem());
        assertEquals(StatusEmprestimo.ATRASADO, outro.getEmprestimoAtivo().getStatus());
    }

    @Test
    void painel_nao_mostra_itens_de_outro_usuario() {
        Usuario outroUsuario = new Usuario("Bia", "bia@email.com", "hash");
        ReflectionTestUtils.setField(outroUsuario, "id", 99L);

        PainelEmprestimos painel = servico.montarPainel(outroUsuario.getId());

        assertTrue(painel.getEmprestadosAgora().isEmpty());
        assertTrue(painel.getHistorico().isEmpty());
    }
}
