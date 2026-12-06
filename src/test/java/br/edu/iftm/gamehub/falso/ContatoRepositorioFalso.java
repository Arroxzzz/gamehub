package br.edu.iftm.gamehub.falso;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.repositorio.ContatoRepositorio;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// DIP: o serviço não sabe que este repositório é de mentira
public class ContatoRepositorioFalso implements ContatoRepositorio {

    private final Map<Long, Contato> contatos = new HashMap<>();
    private long proximoId = 1;

    @Override
    public Optional<Contato> buscar(Long id) {
        return Optional.ofNullable(contatos.get(id));
    }

    @Override
    public void salvar(Contato contato) {
        if (contato.getId() == null) {
            ReflectionTestUtils.setField(contato, "id", proximoId++);
        }
        contatos.put(contato.getId(), contato);
    }

    public int quantidade() {
        return contatos.size();
    }
}
