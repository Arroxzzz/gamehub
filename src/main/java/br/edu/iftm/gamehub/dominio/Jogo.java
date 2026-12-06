package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Jogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String genero;
    private String publicadora;
    private String desenvolvedora;

    protected Jogo() {
    }

    public Jogo(String titulo, String genero, String publicadora, String desenvolvedora) {
        atualizarDados(titulo, genero, publicadora, desenvolvedora);
    }

    public void atualizarDados(String titulo, String genero, String publicadora, String desenvolvedora) {
        this.titulo = titulo;
        this.genero = genero;
        this.publicadora = publicadora;
        this.desenvolvedora = desenvolvedora;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getGenero() {
        return genero;
    }

    public String getPublicadora() {
        return publicadora;
    }

    public String getDesenvolvedora() {
        return desenvolvedora;
    }
}
