package br.edu.iftm.gamehub.controlador;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatoHorasTest {

    private final FormatoHoras formato = new FormatoHoras();

    @Test
    void zero_horas() {
        assertEquals("0 h", formato.formatar(0));
    }

    @Test
    void poucos_segundos_ainda_sao_zero_horas() {
        assertEquals("0 h", formato.formatar(0.001));
    }

    @Test
    void meia_hora_vira_minutos() {
        assertEquals("30 min", formato.formatar(0.5));
    }

    @Test
    void quase_uma_hora_arredonda_para_uma_hora() {
        assertEquals("1 h", formato.formatar(0.999));
    }

    @Test
    void uma_hora() {
        assertEquals("1 h", formato.formatar(1));
    }

    @Test
    void horas_inteiras_arredondam_para_baixo() {
        assertEquals("12 h", formato.formatar(12.5));
        assertEquals("100 h", formato.formatar(100.9));
    }

    @Test
    void sessao_curta_vira_menos_de_um_minuto() {
        assertEquals("menos de 1 min", formato.formatarSessao(0));
        assertEquals("menos de 1 min", formato.formatarSessao(30 / 3600.0));
    }

    @Test
    void sessao_em_minutos() {
        assertEquals("23 min", formato.formatarSessao(23 / 60.0));
    }

    @Test
    void sessao_com_horas_e_minutos() {
        assertEquals("1 h 23 min", formato.formatarSessao(83 / 60.0));
    }

    @Test
    void sessao_com_horas_exatas() {
        assertEquals("2 h", formato.formatarSessao(2));
    }
}
