package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.repositorio.ContatoRepositorio;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// DIP: implementa a interface do repositório usando o Spring Data
@Repository
public class ContatoRepositorioJpa implements ContatoRepositorio {

    private final ContatoSpringData springData;

    public ContatoRepositorioJpa(ContatoSpringData springData) {
        this.springData = springData;
    }

    @Override
    public Optional<Contato> buscar(Long id) {
        return springData.findById(id);
    }

    @Override
    public void salvar(Contato contato) {
        springData.save(contato);
    }
}
