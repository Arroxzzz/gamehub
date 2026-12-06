package br.edu.iftm.gamehub.falso;

import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.repositorio.UsuarioRepositorio;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// DIP: o serviço não sabe que este repositório é de mentira
public class UsuarioRepositorioFalso implements UsuarioRepositorio {

    private final Map<Long, Usuario> usuarios = new HashMap<>();
    private long proximoId = 1;

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarios.values().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst();
    }

    @Override
    public Optional<Usuario> buscar(Long id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    @Override
    public void salvar(Usuario usuario) {
        if (usuario.getId() == null) {
            ReflectionTestUtils.setField(usuario, "id", proximoId++);
        }
        usuarios.put(usuario.getId(), usuario);
    }
}
