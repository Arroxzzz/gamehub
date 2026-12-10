package br.edu.iftm.gamehub.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ItemColecaoTest {

    private final Usuario usuario = new Usuario("Paulo", "paulo@email.com", "hash");
    private final Jogo jogo = new Jogo("Hades", "Roguelike", "Supergiant", "Supergiant");

    private ItemColecao itemComInicioEHoras() {
        ItemColecao item = new ItemDigital(usuario, jogo, Plataforma.PC_STEAM,
                StatusProgresso.JOGANDO, LocalDate.of(2026, 10, 1), "Steam");
        item.atualizarProgresso(StatusProgresso.JOGANDO, 10.0, null);
        return item;
    }

    @Test
    void zerar_grava_conclusao_e_soma_horas() {
        ItemColecao item = itemComInicioEHoras();

        item.atualizarProgresso(StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 10, 29));

        assertEquals(15.0, item.getHorasJogadas());
        assertEquals(LocalDate.of(2026, 10, 29), item.getDataConclusao());
        assertEquals(StatusProgresso.ZERADO, item.getStatusProgresso());
    }

    @Test
    void atualizar_jogo_ja_zerado_sem_data_mantem_conclusao() {
        ItemColecao item = itemComInicioEHoras();
        item.atualizarProgresso(StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 10, 29));

        item.atualizarProgresso(StatusProgresso.ZERADO, 2.0, null);

        assertEquals(LocalDate.of(2026, 10, 29), item.getDataConclusao());
        assertEquals(17.0, item.getHorasJogadas());
    }

    @Test
    void horas_negativas_falham_e_nada_muda() {
        ItemColecao item = itemComInicioEHoras();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.atualizarProgresso(StatusProgresso.ZERADO, -1.0, LocalDate.of(2026, 10, 29)));

        assertEquals("O tempo jogado deve ser igual ou superior a zero", erro.getMessage());
        assertEquals(StatusProgresso.JOGANDO, item.getStatusProgresso());
        assertEquals(10.0, item.getHorasJogadas());
        assertNull(item.getDataConclusao());
    }

    @Test
    void conclusao_antes_do_inicio_falha() {
        ItemColecao item = itemComInicioEHoras();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.atualizarProgresso(StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 9, 30)));

        assertEquals("A data de conclusão não pode ser anterior à data de início", erro.getMessage());
        assertEquals(StatusProgresso.JOGANDO, item.getStatusProgresso());
        assertEquals(10.0, item.getHorasJogadas());
    }

    @Test
    void pausar_deixa_conclusao_nula() {
        ItemColecao item = itemComInicioEHoras();
        item.atualizarProgresso(StatusProgresso.ZERADO, 0, LocalDate.of(2026, 10, 29));

        item.atualizarProgresso(StatusProgresso.PAUSADO, 0, null);

        assertNull(item.getDataConclusao());
    }

    @Test
    void jogando_sem_inicio_define_inicio() {
        ItemColecao item = new ItemDigital(usuario, jogo, Plataforma.PC_STEAM,
                StatusProgresso.QUERO_JOGAR, null, "Steam");

        item.atualizarProgresso(StatusProgresso.JOGANDO, 1.0, LocalDate.of(2026, 11, 2));

        assertEquals(LocalDate.of(2026, 11, 2), item.getDataInicio());
    }

    @Test
    void avaliar_cria_avaliacao() {
        ItemColecao item = itemComInicioEHoras();

        Avaliacao avaliacao = item.avaliar(9.5, "Excelente campanha");

        assertEquals(9.5, avaliacao.getNota());
        assertEquals("Excelente campanha", avaliacao.getResenha());
        assertSame(avaliacao, item.getAvaliacao());
    }

    @Test
    void avaliar_de_novo_atualiza_a_mesma() {
        ItemColecao item = itemComInicioEHoras();
        Avaliacao primeira = item.avaliar(9.5, "Excelente campanha");

        Avaliacao segunda = item.avaliar(7.0, "Cansou no fim");

        assertSame(primeira, segunda);
        assertEquals(7.0, item.getAvaliacao().getNota());
    }

    @Test
    void avaliar_com_nota_invalida_falha() {
        ItemColecao item = itemComInicioEHoras();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.avaliar(11.0, "Nota alta demais"));

        assertEquals("Nota fora da faixa permitida", erro.getMessage());
        assertNull(item.getAvaliacao());
    }

    private ItemColecao itemComStatus(StatusProgresso status) {
        return new ItemDigital(usuario, jogo, Plataforma.PC_STEAM, status, null, "Steam");
    }

    @Test
    void sessao_de_90_minutos_soma_uma_hora_e_meia() {
        ItemColecao item = itemComInicioEHoras();
        Instant inicio = Instant.parse("2026-12-09T20:00:00Z");

        item.iniciarSessao(inicio);
        double horas = item.encerrarSessao(inicio.plusSeconds(90 * 60));

        assertEquals(1.5, horas);
        assertEquals(11.5, item.getHorasJogadas());
        assertFalse(item.temSessaoAtiva());
    }

    @Test
    void iniciar_sessao_move_quero_jogar_para_jogando_e_preenche_inicio() {
        ItemColecao item = itemComStatus(StatusProgresso.QUERO_JOGAR);

        // 02:00 UTC ainda é o dia anterior em São Paulo
        item.iniciarSessao(Instant.parse("2026-12-10T02:00:00Z"));

        assertEquals(StatusProgresso.JOGANDO, item.getStatusProgresso());
        assertEquals(LocalDate.of(2026, 12, 9), item.getDataInicio());
    }

    @Test
    void iniciar_sessao_mantem_status_de_conclusao() {
        ItemColecao item = itemComStatus(StatusProgresso.ZERADO);

        item.iniciarSessao(Instant.parse("2026-12-09T20:00:00Z"));

        assertEquals(StatusProgresso.ZERADO, item.getStatusProgresso());
    }

    @Test
    void iniciar_sessao_duas_vezes_falha() {
        ItemColecao item = itemComInicioEHoras();
        item.iniciarSessao(Instant.parse("2026-12-09T20:00:00Z"));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.iniciarSessao(Instant.parse("2026-12-09T20:05:00Z")));

        assertEquals("O contador deste jogo já está ligado", erro.getMessage());
    }

    @Test
    void encerrar_sessao_sem_iniciar_falha() {
        ItemColecao item = itemComInicioEHoras();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.encerrarSessao(Instant.parse("2026-12-09T20:00:00Z")));

        assertEquals("O contador deste jogo não está ligado", erro.getMessage());
    }

    @Test
    void descartar_sessao_nao_soma_horas() {
        ItemColecao item = itemComInicioEHoras();
        item.iniciarSessao(Instant.parse("2026-12-09T20:00:00Z"));

        item.descartarSessao();

        assertFalse(item.temSessaoAtiva());
        assertEquals(10.0, item.getHorasJogadas());
    }
}
