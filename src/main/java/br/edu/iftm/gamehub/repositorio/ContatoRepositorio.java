package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.Contato;

import java.util.Optional;

// DIP: o serviço depende desta interface, não do Spring Data
public interface ContatoRepositorio {

    Optional<Contato> buscar(Long id);

    void salvar(Contato contato);
}
