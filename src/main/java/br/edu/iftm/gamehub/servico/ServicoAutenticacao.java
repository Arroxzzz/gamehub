package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.infraestrutura.seguranca.CodificadorSenha;
import br.edu.iftm.gamehub.repositorio.UsuarioRepositorio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

// Cada caso de uso roda em uma transação
@Service
@Transactional
public class ServicoAutenticacao {

    private static final Logger log = LoggerFactory.getLogger(ServicoAutenticacao.class);
    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int TAMANHO_SENHA_TEMPORARIA = 8;

    private final UsuarioRepositorio usuarios;
    private final CodificadorSenha codificador;

    public ServicoAutenticacao(UsuarioRepositorio usuarios, CodificadorSenha codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    public Usuario cadastrar(String nome, String email, String senha) {
        String emailNormalizado = normalizar(email);
        if (usuarios.buscarPorEmail(emailNormalizado).isPresent()) {
            throw new RegraNegocioException("Já existe uma conta com este e-mail");
        }
        if (senha == null || senha.length() < 6) {
            throw new RegraNegocioException("A senha deve ter pelo menos 6 caracteres");
        }
        if (senha.length() > 72) {
            throw new RegraNegocioException("A senha deve ter no máximo 72 caracteres"); // bcrypt aceita até 72 bytes
        }
        Usuario usuario = new Usuario(nome, emailNormalizado, codificador.codificar(senha));
        usuarios.salvar(usuario);
        return usuario;
    }

    public boolean autenticar(String email, String senha) {
        return usuarios.buscarPorEmail(normalizar(email))
                .map(usuario -> codificador.confere(senha, usuario.getSenhaHash()))
                .orElse(false);
    }

    public void recuperarCredenciais(String email) {
        String emailNormalizado = normalizar(email);
        // E-mail desconhecido não gera erro: não revela quais contas existem
        usuarios.buscarPorEmail(emailNormalizado).ifPresent(usuario -> {
            String senhaTemporaria = gerarSenhaTemporaria();
            usuario.definirSenhaHash(codificador.codificar(senhaTemporaria));
            usuarios.salvar(usuario);
            // Simplificação: o log faz o papel do e-mail
            log.info("Senha temporária de {}: {}", emailNormalizado, senhaTemporaria);
        });
    }

    // Acréscimo ao diagrama: a sessão precisa do usuário
    public Usuario buscarPorEmail(String email) {
        return usuarios.buscarPorEmail(normalizar(email))
                .orElseThrow(() -> new RegraNegocioException("E-mail ou senha inválidos"));
    }

    // Acréscimo ao diagrama: a sessão guarda só o id do usuário
    public Usuario buscar(Long id) {
        return usuarios.buscar(id)
                .orElseThrow(() -> new RegraNegocioException("E-mail ou senha inválidos"));
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }

    private String gerarSenhaTemporaria() {
        SecureRandom sorteio = new SecureRandom();
        StringBuilder senha = new StringBuilder();
        for (int i = 0; i < TAMANHO_SENHA_TEMPORARIA; i++) {
            senha.append(CARACTERES.charAt(sorteio.nextInt(CARACTERES.length())));
        }
        return senha.toString();
    }
}
