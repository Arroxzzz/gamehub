package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.dominio.Emprestavel;
import br.edu.iftm.gamehub.dominio.Emprestimo;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusEmprestimo;
import br.edu.iftm.gamehub.repositorio.ContatoRepositorio;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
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

    // UC06 A1: só vale contato que o dono do item já usou (M3: bloqueia contato de outro usuário)
    public void emprestar(Long idItem, Long idContato, LocalDate dataPrevista) {
        ItemColecao item = buscarItem(idItem);
        Emprestavel emprestavel = comoEmprestavel(item);
        Contato contato = contatosUsados(item.getUsuario().getId()).stream()
                .filter(usado -> usado.getId().equals(idContato))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Informe o nome do contato"));
        emprestavel.emprestar(contato, dataPrevista);
        itens.salvar(item);
    }

    // Acréscimo ao diagrama: UC06 com contato novo numa transação só
    public void emprestarParaContatoNovo(Long idItem, String nome, String telefone, LocalDate dataPrevista) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Informe o nome do contato");
        }
        ItemColecao item = buscarItem(idItem);
        Emprestavel emprestavel = comoEmprestavel(item);
        Contato contato = new Contato(nome, telefone);
        // O domínio valida RN3 e FE02 antes de qualquer coisa ser salva: contato órfão não existe
        emprestavel.emprestar(contato, dataPrevista);
        contatos.salvar(contato);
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

    // Acréscimo ao diagrama: fluxo A1 do UC06 (escolher um contato já usado)
    public List<Contato> contatosUsados(Long idUsuario) {
        Map<Long, Contato> semRepeticao = new HashMap<>();
        for (ItemColecao item : itens.listarDoUsuario(idUsuario, FiltroColecao.vazio())) {
            if (item instanceof Emprestavel emprestavel) {
                for (Emprestimo emprestimo : emprestavel.getHistorico()) {
                    semRepeticao.put(emprestimo.getContato().getId(), emprestimo.getContato());
                }
            }
        }
        return semRepeticao.values().stream()
                .sorted(Comparator.comparing(Contato::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // Acréscimo ao diagrama: tela de empréstimos, com os empréstimos de todos os itens físicos do usuário
    public PainelEmprestimos montarPainel(Long idUsuario) {
        FiltroColecao soFisicos = new FiltroColecao(null, "FISICA", null, null, null);
        List<RegistroEmprestimo> registros = new ArrayList<>();
        for (ItemColecao item : itens.listarDoUsuario(idUsuario, soFisicos)) {
            if (item instanceof ItemFisico fisico) {
                atualizarAtraso(fisico);
                for (Emprestimo emprestimo : fisico.getHistorico()) {
                    registros.add(new RegistroEmprestimo(fisico, emprestimo));
                }
            }
        }
        return new PainelEmprestimos(registros);
    }

    // Diagrama de Atividades: o Sistema verifica o prazo
    private void atualizarAtraso(ItemFisico fisico) {
        Emprestimo ativo = fisico.getEmprestimoAtivo();
        if (ativo == null) {
            return;
        }
        StatusEmprestimo antes = ativo.getStatus();
        ativo.verificarAtraso();
        if (ativo.getStatus() != antes) {
            itens.salvar(fisico);
        }
    }

    private ItemColecao buscarItem(Long idItem) {
        return itens.buscar(idItem)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado"));
    }

    // FE01 (UC06): a tela já esconde o botão, mas o serviço também protege
    private Emprestavel comoEmprestavel(ItemColecao item) {
        if (item instanceof Emprestavel emprestavel) {
            return emprestavel;
        }
        throw new RegraNegocioException("Jogos em formato digital não admitem empréstimo físico");
    }
}
