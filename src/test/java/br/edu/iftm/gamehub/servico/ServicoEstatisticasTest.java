package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.falso.JogoRepositorioFalso;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoEstatisticasTest {

    private ItemColecaoRepositorioFalso itens;
    private ServicoEstatisticas servico;
    private Usuario usuario;
    private Jogo jogo;

    @BeforeEach
    void preparar() {
        itens = new ItemColecaoRepositorioFalso();
        servico = new ServicoEstatisticas(itens);
        UsuarioRepositorioFalso usuarios = new UsuarioRepositorioFalso();
        usuario = new Usuario("Ana", "ana@email.com", "hash");
        usuarios.salvar(usuario);
        JogoRepositorioFalso jogos = new JogoRepositorioFalso();
        jogo = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");
        jogos.salvar(jogo);
    }

    private ItemDigital novoItem(Plataforma plataforma, StatusProgresso status, double horas) {
        ItemDigital item = new ItemDigital(usuario, jogo, plataforma,
                StatusProgresso.QUERO_JOGAR, null, "Steam");
        item.atualizarProgresso(status, horas, null);
        itens.salvar(item);
        return item;
    }

    @Test
    void gerar_colecaoVazia_retornaZeros() {
        Estatisticas e = servico.gerar(usuario.getId());

        assertEquals(0, e.getTotalItens());
        assertEquals(0.0, e.getPercentualConcluido());
        assertEquals(0.0, e.getMediaNotas());
        assertEquals(0.0, e.getHorasTotais());
        assertTrue(e.getQuantidadePorPlataforma().isEmpty());
        assertTrue(e.getQuantidadePorStatus().isEmpty());
    }

    @Test
    void percentual_conta_so_zerado_e_platinado() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.PLATINADO, 0);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 0);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ABANDONADO, 0);

        assertEquals(50.0, servico.gerar(usuario.getId()).getPercentualConcluido());
    }

    @Test
    void media_ignora_itens_sem_avaliacao() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0).avaliar(8, "");
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0).avaliar(10, "");
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 0);

        assertEquals(9.0, servico.gerar(usuario.getId()).getMediaNotas());
    }

    @Test
    void horas_e_contagens() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 10);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 5.5);
        novoItem(Plataforma.RETRO, StatusProgresso.JOGANDO, 2);

        Estatisticas e = servico.gerar(usuario.getId());

        assertEquals(3, e.getTotalItens());
        assertEquals(17.5, e.getHorasTotais());
        assertEquals(2L, e.getQuantidadePorPlataforma().get(Plataforma.PC_STEAM));
        assertEquals(1L, e.getQuantidadePorPlataforma().get(Plataforma.RETRO));
        assertEquals(2L, e.getQuantidadePorStatus().get(StatusProgresso.JOGANDO));
        assertEquals(1L, e.getQuantidadePorStatus().get(StatusProgresso.ZERADO));
        assertEquals(2, e.getQuantidadePorPlataforma().size());
    }

    // ---- Retrospectiva ----

    private ItemDigital novoItemDoJogo(Jogo jogoDoItem, Plataforma plataforma, double horas) {
        ItemDigital item = new ItemDigital(usuario, jogoDoItem, plataforma,
                StatusProgresso.QUERO_JOGAR, null, "Steam");
        item.atualizarProgresso(StatusProgresso.JOGANDO, horas, null);
        itens.salvar(item);
        return item;
    }

    private Jogo novoJogo(String titulo, String genero) {
        return new Jogo(titulo, genero, "Editora", "Estúdio");
    }

    @Test
    void retrospectiva_estanteVazia_retornaTudoZeradoOuNulo() {
        Retrospectiva r = servico.gerarRetrospectiva(usuario.getId());

        assertEquals(0, r.getTotalItens());
        assertEquals(0.0, r.getHorasTotais());
        assertEquals(0, r.getConcluidos());
        assertNull(r.getMediaNotas());
        assertTrue(r.getMaisJogados().isEmpty());
        assertTrue(r.getHorasPorPlataforma().isEmpty());
        assertTrue(r.getQuantidadePorStatus().isEmpty());
        assertNull(r.getMelhorAvaliado());
        assertNull(r.getGeneroFavorito());
        assertEquals(0, r.getEmprestadosAgora());
    }

    @Test
    void retrospectiva_maisJogados_ficaEmOrdemDecrescenteELimitaEmCinco() {
        for (int horas = 1; horas <= 7; horas++) {
            novoItemDoJogo(novoJogo("Jogo " + horas, "RPG"), Plataforma.PC_STEAM, horas);
        }

        List<ItemColecao> top = servico.gerarRetrospectiva(usuario.getId()).getMaisJogados();

        assertEquals(5, top.size());
        assertEquals(7.0, top.get(0).getHorasJogadas());
        assertEquals(3.0, top.get(4).getHorasJogadas());
    }

    @Test
    void retrospectiva_maisJogados_ignoraItensSemHoras() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.QUERO_JOGAR, 0);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 4);

        assertEquals(1, servico.gerarRetrospectiva(usuario.getId()).getMaisJogados().size());
    }

    @Test
    void retrospectiva_totais_somamHorasItensEConcluidos() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 10);
        novoItem(Plataforma.RETRO, StatusProgresso.PLATINADO, 5.5);
        novoItem(Plataforma.RETRO, StatusProgresso.JOGANDO, 2);

        Retrospectiva r = servico.gerarRetrospectiva(usuario.getId());

        assertEquals(3, r.getTotalItens());
        assertEquals(17.5, r.getHorasTotais());
        assertEquals(17, r.getHorasInteiras());
        assertEquals(2, r.getConcluidos()); // RN2
        assertEquals(1L, r.getQuantidadePorStatus().get(StatusProgresso.JOGANDO));
    }

    @Test
    void retrospectiva_diasSeguidos_arredondaParaBaixo() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 50);

        assertEquals(2, servico.gerarRetrospectiva(usuario.getId()).getDiasSeguidos());
    }

    @Test
    void retrospectiva_horasPorPlataforma_ordenaDaMaiorParaAMenorSemZeradas() {
        novoItem(Plataforma.RETRO, StatusProgresso.JOGANDO, 3);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 6);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 4);
        novoItem(Plataforma.PLAYSTATION_5, StatusProgresso.QUERO_JOGAR, 0);

        Retrospectiva r = servico.gerarRetrospectiva(usuario.getId());

        assertEquals(List.of(Plataforma.PC_STEAM, Plataforma.RETRO), List.copyOf(r.getHorasPorPlataforma().keySet()));
        assertEquals(10.0, r.getMaiorHorasPorPlataforma());
    }

    @Test
    void retrospectiva_media_consideraSoItensAvaliados() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0).avaliar(8, "");
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0).avaliar(9, "");
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 0);

        assertEquals(8.5, servico.gerarRetrospectiva(usuario.getId()).getMediaNotas());
    }

    @Test
    void retrospectiva_notaMaisAlta_devolveOItemMelhorAvaliado() {
        novoItemDoJogo(novoJogo("Ruim", "RPG"), Plataforma.PC_STEAM, 1).avaliar(5, "");
        novoItemDoJogo(novoJogo("Ótimo", "RPG"), Plataforma.PC_STEAM, 1).avaliar(9.5, "");
        novoItemDoJogo(novoJogo("Sem nota", "RPG"), Plataforma.PC_STEAM, 1);

        Retrospectiva r = servico.gerarRetrospectiva(usuario.getId());

        assertEquals("Ótimo", r.getMelhorAvaliado().getJogo().getTitulo());
    }

    @Test
    void retrospectiva_generoFavorito_eOQueTemMaisHoras() {
        novoItemDoJogo(novoJogo("A", "Ação"), Plataforma.PC_STEAM, 5);
        novoItemDoJogo(novoJogo("B", "RPG"), Plataforma.PC_STEAM, 3);
        novoItemDoJogo(novoJogo("C", "RPG"), Plataforma.PC_STEAM, 4);

        assertEquals("RPG", servico.gerarRetrospectiva(usuario.getId()).getGeneroFavorito());
    }

    @Test
    void retrospectiva_generoFavorito_semHorasOuSemGeneroFicaNulo() {
        novoItemDoJogo(novoJogo("A", "Ação"), Plataforma.PC_STEAM, 0);
        novoItemDoJogo(novoJogo("B", " "), Plataforma.PC_STEAM, 8);

        assertNull(servico.gerarRetrospectiva(usuario.getId()).getGeneroFavorito());
    }

    @Test
    void retrospectiva_emprestadosAgora_contaSoItensFisicosComEmprestimoAtivo() {
        ItemFisico emprestado = new ItemFisico(usuario, jogo, Plataforma.PLAYSTATION_5,
                StatusProgresso.QUERO_JOGAR, null);
        emprestado.emprestar(new Contato("Beto", "3499999-0000"), LocalDate.now().plusDays(7));
        itens.salvar(emprestado);
        ItemFisico devolvido = new ItemFisico(usuario, jogo, Plataforma.PLAYSTATION_5,
                StatusProgresso.QUERO_JOGAR, null);
        devolvido.emprestar(new Contato("Caio", "3499999-1111"), LocalDate.now().plusDays(7));
        devolvido.registrarDevolucao(null);
        itens.salvar(devolvido);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 1);

        assertEquals(1, servico.gerarRetrospectiva(usuario.getId()).getEmprestadosAgora());
    }
}
