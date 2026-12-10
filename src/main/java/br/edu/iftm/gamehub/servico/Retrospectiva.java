package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;

import java.util.List;
import java.util.Map;

// Acréscimo ao diagrama: resumo da estante para a tela de retrospectiva (só dados, sem regra)
public class Retrospectiva {

    private final int totalItens;
    private final double horasTotais;
    private final long concluidos;
    private final Double mediaNotas; // nulo quando nenhum item foi avaliado
    private final List<ItemColecao> maisJogados;
    private final Map<Plataforma, Double> horasPorPlataforma;
    private final Map<StatusProgresso, Long> quantidadePorStatus;
    private final ItemColecao melhorAvaliado; // nulo quando nenhum item foi avaliado
    private final String generoFavorito; // nulo quando nenhum gênero tem horas
    private final long emprestadosAgora;

    public Retrospectiva(int totalItens, double horasTotais, long concluidos, Double mediaNotas,
                         List<ItemColecao> maisJogados, Map<Plataforma, Double> horasPorPlataforma,
                         Map<StatusProgresso, Long> quantidadePorStatus, ItemColecao melhorAvaliado,
                         String generoFavorito, long emprestadosAgora) {
        this.totalItens = totalItens;
        this.horasTotais = horasTotais;
        this.concluidos = concluidos;
        this.mediaNotas = mediaNotas;
        this.maisJogados = maisJogados;
        this.horasPorPlataforma = horasPorPlataforma;
        this.quantidadePorStatus = quantidadePorStatus;
        this.melhorAvaliado = melhorAvaliado;
        this.generoFavorito = generoFavorito;
        this.emprestadosAgora = emprestadosAgora;
    }

    public int getTotalItens() {
        return totalItens;
    }

    public double getHorasTotais() {
        return horasTotais;
    }

    public long getHorasInteiras() {
        return (long) horasTotais;
    }

    public long getDiasSeguidos() {
        return getHorasInteiras() / 24;
    }

    public long getConcluidos() {
        return concluidos;
    }

    public Double getMediaNotas() {
        return mediaNotas;
    }

    public List<ItemColecao> getMaisJogados() {
        return maisJogados;
    }

    public Map<Plataforma, Double> getHorasPorPlataforma() {
        return horasPorPlataforma;
    }

    // A primeira plataforma é a que mais tem horas: serve de 100% para as barras
    public double getMaiorHorasPorPlataforma() {
        return horasPorPlataforma.values().stream().findFirst().orElse(0.0);
    }

    public Map<StatusProgresso, Long> getQuantidadePorStatus() {
        return quantidadePorStatus;
    }

    public ItemColecao getMelhorAvaliado() {
        return melhorAvaliado;
    }

    public String getGeneroFavorito() {
        return generoFavorito;
    }

    public long getEmprestadosAgora() {
        return emprestadosAgora;
    }
}
