package br.edu.iftm.gamehub.controlador;

import org.springframework.stereotype.Component;

// Acréscimo ao diagrama: mostra o tempo como nos consoles (horas inteiras; abaixo de 1 h, minutos)
@Component("formatoHoras")
public class FormatoHoras {

    public String formatar(double horas) {
        if (horas <= 0) {
            return "0 h";
        }
        if (horas < 1) {
            return formatarMinutos(horas);
        }
        return (long) Math.floor(horas) + " h";
    }

    // Tempo de uma sessão do "Jogar agora": "menos de 1 min", "23 min", "1 h 23 min", "2 h"
    public String formatarSessao(double horas) {
        if (horas * 60 < 1) {
            return "menos de 1 min";
        }
        long minutos = Math.round(horas * 60);
        long horasInteiras = minutos / 60;
        long minutosRestantes = minutos % 60;
        if (horasInteiras == 0) {
            return minutosRestantes + " min";
        }
        return minutosRestantes == 0 ? horasInteiras + " h" : horasInteiras + " h " + minutosRestantes + " min";
    }

    private String formatarMinutos(double horas) {
        long minutos = Math.round(horas * 60);
        if (minutos == 0) {
            return "0 h"; // poucos segundos ainda não contam
        }
        return minutos == 60 ? "1 h" : minutos + " min";
    }
}
