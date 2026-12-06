package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

// Cada caso de uso roda em uma transação
// SRP: o serviço só orquestra (buscar, chamar o domínio, salvar); as regras estão no ItemColecao
@Service
@Transactional
public class ServicoProgresso {

    private final ItemColecaoRepositorio itens;

    public ServicoProgresso(ItemColecaoRepositorio itens) {
        this.itens = itens;
    }

    // UC04
    public void atualizar(Long idItem, StatusProgresso status, double horas, LocalDate data) {
        ItemColecao item = buscarItem(idItem);
        item.atualizarProgresso(status, horas, data);
        itens.salvar(item);
    }

    public void avaliar(Long idItem, double nota, String resenha) {
        ItemColecao item = buscarItem(idItem);
        item.avaliar(nota, resenha);
        itens.salvar(item);
    }

    private ItemColecao buscarItem(Long idItem) {
        return itens.buscar(idItem)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado"));
    }
}
