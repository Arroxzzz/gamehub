package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;

import java.util.Map;

public class Estatisticas {

    private final int totalItens;
    private final double percentualConcluido;
    private final double mediaNotas;
    private final double horasTotais;
    private final Map<Plataforma, Long> quantidadePorPlataforma;
    private final Map<StatusProgresso, Long> quantidadePorStatus;

    public Estatisticas(int totalItens, double percentualConcluido, double mediaNotas, double horasTotais,
                        Map<Plataforma, Long> quantidadePorPlataforma,
                        Map<StatusProgresso, Long> quantidadePorStatus) {
        this.totalItens = totalItens;
        this.percentualConcluido = percentualConcluido;
        this.mediaNotas = mediaNotas;
        this.horasTotais = horasTotais;
        this.quantidadePorPlataforma = quantidadePorPlataforma;
        this.quantidadePorStatus = quantidadePorStatus;
    }

    public int getTotalItens() {
        return totalItens;
    }

    public double getPercentualConcluido() {
        return percentualConcluido;
    }

    public double getMediaNotas() {
        return mediaNotas;
    }

    public double getHorasTotais() {
        return horasTotais;
    }

    public Map<Plataforma, Long> getQuantidadePorPlataforma() {
        return quantidadePorPlataforma;
    }

    public Map<StatusProgresso, Long> getQuantidadePorStatus() {
        return quantidadePorStatus;
    }
}
