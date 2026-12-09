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

    private String formatarMinutos(double horas) {
        long minutos = Math.round(horas * 60);
        return minutos == 60 ? "1 h" : minutos + " min";
    }
}
