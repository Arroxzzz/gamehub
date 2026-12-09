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
}
