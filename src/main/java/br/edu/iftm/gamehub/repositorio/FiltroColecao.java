package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;

// Especialista na Informação: o filtro sabe se um item serve.
// Campo null (ou tipoMidia em branco) não filtra nada.
public class FiltroColecao {

    private final StatusProgresso status;
    private final String tipoMidia;
    private final Plataforma plataforma;
    private final Double notaMinima;
    private final Double notaMaxima;

    public FiltroColecao(StatusProgresso status, String tipoMidia, Plataforma plataforma,
                         Double notaMinima, Double notaMaxima) {
        this.status = status;
        this.tipoMidia = tipoMidia;
        this.plataforma = plataforma;
        this.notaMinima = notaMinima;
        this.notaMaxima = notaMaxima;
    }

    public static FiltroColecao vazio() {
        return new FiltroColecao(null, null, null, null, null);
    }

    public boolean aceita(ItemColecao item) {
        return aceitaStatus(item) && aceitaTipoMidia(item)
                && aceitaPlataforma(item) && aceitaNota(item);
    }

    private boolean aceitaStatus(ItemColecao item) {
        return status == null || item.getStatusProgresso() == status;
    }

    private boolean aceitaTipoMidia(ItemColecao item) {
        return tipoMidia == null || tipoMidia.isBlank() || item.getTipoMidia().equals(tipoMidia);
    }

    private boolean aceitaPlataforma(ItemColecao item) {
        return plataforma == null || item.getPlataforma() == plataforma;
    }

    private boolean aceitaNota(ItemColecao item) {
        if (notaMinima == null && notaMaxima == null) {
            return true;
        }
        if (item.getAvaliacao() == null) {
            return false; // sem avaliação não há nota para comparar
        }
        double nota = item.getAvaliacao().getNota();
        return (notaMinima == null || nota >= notaMinima)
                && (notaMaxima == null || nota <= notaMaxima);
    }

    public StatusProgresso getStatus() {
        return status;
    }

    public String getTipoMidia() {
        return tipoMidia;
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public Double getNotaMinima() {
        return notaMinima;
    }

    public Double getNotaMaxima() {
        return notaMaxima;
    }
}
