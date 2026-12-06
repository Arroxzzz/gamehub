package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.Usuario;

import java.util.Optional;

// DIP: o serviço depende desta interface, não do Spring Data
public interface UsuarioRepositorio {

    Optional<Usuario> buscarPorEmail(String email);

    // Acréscimo ao diagrama: a sessão guarda só o id do usuário
    Optional<Usuario> buscar(Long id);

    void salvar(Usuario usuario);
}
