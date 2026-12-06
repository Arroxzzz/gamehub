package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// DIP: implementa a interface do repositório usando o Spring Data
@Repository
public class UsuarioRepositorioJpa implements UsuarioRepositorio {

    private final UsuarioSpringData springData;

    public UsuarioRepositorioJpa(UsuarioSpringData springData) {
        this.springData = springData;
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return springData.findByEmail(email);
    }

    @Override
    public Optional<Usuario> buscar(Long id) {
        return springData.findById(id);
    }

    @Override
    public void salvar(Usuario usuario) {
        springData.save(usuario);
    }
}
