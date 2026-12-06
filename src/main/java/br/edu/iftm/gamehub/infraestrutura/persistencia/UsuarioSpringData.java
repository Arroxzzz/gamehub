package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface UsuarioSpringData extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
}
