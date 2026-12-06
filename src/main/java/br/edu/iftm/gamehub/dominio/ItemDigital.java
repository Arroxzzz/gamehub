package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("DIGITAL")
public class ItemDigital extends ItemColecao {

    private String loja;

    protected ItemDigital() {
    }

    public ItemDigital(Usuario usuario, Jogo jogo, Plataforma plataforma,
                       StatusProgresso statusProgresso, LocalDate dataInicio, String loja) {
        super(usuario, jogo, plataforma, statusProgresso, dataInicio);
        this.loja = loja;
    }

    public String getLoja() {
        return loja;
    }

    @Override
    public String getTipoMidia() {
        return "DIGITAL";
    }
}
