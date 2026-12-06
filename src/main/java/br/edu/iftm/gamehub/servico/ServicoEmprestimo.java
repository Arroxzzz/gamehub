package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.dominio.Emprestavel;
import br.edu.iftm.gamehub.dominio.Emprestimo;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.repositorio.ContatoRepositorio;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Cada caso de uso roda em uma transação
@Service
@Transactional
public class ServicoEmprestimo {

    private final ItemColecaoRepositorio itens;
    private final ContatoRepositorio contatos;

    public ServicoEmprestimo(ItemColecaoRepositorio itens, ContatoRepositorio contatos) {
        this.itens = itens;
        this.contatos = contatos;
    }

    // UC06
    public void emprestar(Long idItem, Long idContato, LocalDate dataPrevista) {
        ItemColecao item = buscarItem(idItem);
        // FE01: a tela já esconde o botão, mas o serviço também protege
        if (!(item instanceof Emprestavel emprestavel)) {
            throw new RegraNegocioException("Jogos em formato digital não admitem empréstimo físico");
        }
        Contato contato = contatos.buscar(idContato)
                .orElseThrow(() -> new RegraNegocioException("Informe o nome do contato"));
        emprestavel.emprestar(contato, dataPrevista);
        itens.salvar(item);
    }

    public void devolver(Long idItem, LocalDate data) {
        ItemColecao item = buscarItem(idItem);
        if (!(item instanceof Emprestavel emprestavel)) {
            throw new RegraNegocioException("Este item não está emprestado");
        }
        emprestavel.registrarDevolucao(data);
        itens.salvar(item);
    }

    // Acréscimo ao diagrama: contato novo no UC06
    public Contato cadastrarContato(String nome, String telefone) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Informe o nome do contato");
        }
        Contato contato = new Contato(nome, telefone);
        contatos.salvar(contato);
        return contato;
    }

    // Acréscimo ao diagrama: fluxo A1 do UC06 (escolher um contato já usado)
    public List<Contato> contatosUsados(Long idUsuario) {
        Map<Long, Contato> semRepeticao = new HashMap<>();
        for (ItemColecao item : itens.listarDoUsuario(idUsuario, FiltroColecao.vazio())) {
            if (item instanceof ItemFisico fisico) {
                for (Emprestimo emprestimo : fisico.getHistorico()) {
                    semRepeticao.put(emprestimo.getContato().getId(), emprestimo.getContato());
                }
            }
        }
        return semRepeticao.values().stream()
                .sorted(Comparator.comparing(Contato::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private ItemColecao buscarItem(Long idItem) {
        return itens.buscar(idItem)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado"));
    }
}
