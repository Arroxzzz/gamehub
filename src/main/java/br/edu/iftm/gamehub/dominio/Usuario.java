package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(unique = true, nullable = false)
    private String email;

    private String senhaHash;
    // Acréscimo ao diagrama: o perfil de administrador (UC11–UC13)
    private boolean administrador;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    private List<ItemColecao> itens = new ArrayList<>();

    protected Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }

    // Acréscimo ao diagrama: a recuperação de credenciais (UC01) troca a senha
    public void definirSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    // Acréscimo ao diagrama: o perfil de administrador (UC11–UC13)
    public void tornarAdministrador() {
        this.administrador = true;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    // Acréscimo ao diagrama: o perfil de administrador (UC11–UC13)
    public boolean isAdministrador() {
        return administrador;
    }

    // Encapsulamento: a lista sai só para leitura
    public List<ItemColecao> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
