# GameHub (código)

Sistema web de gestão de jogos pessoais. Projeto de APOO, IFTM Paracatu, ADS 5º período.
Java 21, Spring Boot, Thymeleaf, JPA e PostgreSQL.

## Como rodar

1. Deixe um PostgreSQL local ligado, com usuário `gamehub`, senha `gamehub` e banco `gamehub`.
2. Na pasta do projeto, rode `./mvnw spring-boot:run`.
3. Abra http://localhost:8080.

Para outro banco (por exemplo Supabase), defina as variáveis de ambiente `DB_URL`, `DB_USUARIO` e `DB_SENHA`.
Sem elas, vale o Postgres local acima.

Usuários de exemplo (criados na primeira execução):

| E-mail | Senha | Perfil |
|---|---|---|
| admin@gamehub.com | admin123 | administrador (UC11 a UC13) |
| jogador@gamehub.com | jogador123 | jogador |

## No ar (produção)

O `Dockerfile` diz como o Render monta e roda o sistema; o banco fica no Supabase.
No Render, defina as variáveis:

| Variável | O que é |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host do pooler do Supabase>:5432/postgres?sslmode=require` |
| `DB_USUARIO` | usuário do Supabase (`postgres.<id do projeto>`) |
| `DB_SENHA` | senha do banco no Supabase |
| `ADMIN_SENHA` | senha do admin criado na primeira execução (sem ela, seria `admin123`) |

A porta vem do próprio Render (variável `PORT`).

## Como rodar os testes

`./mvnw test` (o Postgres precisa estar ligado, porque um teste sobe a aplicação inteira).

## Diagrama para código

Pacote raiz: `src/main/java/br/edu/iftm/gamehub/`.

| Classe ou interface do diagrama | Arquivo |
|---|---|
| ControladorColecao | `controlador/ControladorColecao.java` |
| ControladorProgresso | `controlador/ControladorProgresso.java` |
| ControladorEmprestimo | `controlador/ControladorEmprestimo.java` |
| ServicoColecao | `servico/ServicoColecao.java` |
| ServicoProgresso | `servico/ServicoProgresso.java` |
| ServicoEmprestimo | `servico/ServicoEmprestimo.java` |
| ServicoEstatisticas (e Estatisticas) | `servico/ServicoEstatisticas.java`, `servico/Estatisticas.java` |
| ServicoExportacao | `servico/ServicoExportacao.java` |
| ServicoAutenticacao | `servico/ServicoAutenticacao.java` |
| ItemColecaoRepositorio | `repositorio/ItemColecaoRepositorio.java` |
| UsuarioRepositorio | `repositorio/UsuarioRepositorio.java` |
| JogoRepositorio | `repositorio/JogoRepositorio.java` |
| ContatoRepositorio | `repositorio/ContatoRepositorio.java` |
| FiltroColecao | `repositorio/FiltroColecao.java` |
| Implementações JPA dos repositórios | `infraestrutura/persistencia/*RepositorioJpa.java` |
| Usuario, Jogo, Contato, Avaliacao, Emprestimo | `dominio/` (um arquivo para cada) |
| ItemColecao (abstrata), ItemFisico, ItemDigital | `dominio/ItemColecao.java`, `dominio/ItemFisico.java`, `dominio/ItemDigital.java` |
| Emprestavel (interface) | `dominio/Emprestavel.java` |
| Enums StatusProgresso, StatusEmprestimo, Plataforma | `dominio/` |
| CodificadorSenha, CodificadorBcrypt, CodificadorArgon2 | `infraestrutura/seguranca/` |
| ExportadorColecao, ExportadorJson, ExportadorCsv, ExportadorPlanilha (xlsx) | `infraestrutura/exportacao/` |

### Onde cada ponto da atividade GRASP e SOLID aparece

- **P1** (Usuario com responsabilidades demais): `dominio/Usuario.java` guarda só dados da conta; coleção, progresso e empréstimo ficam em `servico/`.
- **P2** (entidades não se salvam): as entidades em `dominio/` não conhecem o banco; `repositorio/*Repositorio.java` são as interfaces e `infraestrutura/persistencia/` as implementações (DIP). Os testes usam repositórios falsos em `src/test/.../falso/`.
- **P3** (Controlador e Criador): `controlador/` só liga tela e serviço; `ItemColecao.avaliar` e `ItemFisico.emprestar` criam `Avaliacao` e `Emprestimo`.
- **P4** (sem `if` por tipo): `servico/ServicoExportacao.java` escolhe o exportador da lista, sem `if` por formato; `dominio/StatusProgresso.java` responde `ehConclusao()`.
- **P5** (digital não empresta): `dominio/Emprestavel.java` é implementada só por `ItemFisico`; `ItemDigital` não tem empréstimo.
- **P6** (autenticação presa ao hash): `servico/ServicoAutenticacao.java` depende de `infraestrutura/seguranca/CodificadorSenha.java`; a escolha do algoritmo está em `ConfiguracaoSeguranca.java`.

## Acréscimos ao diagrama

Cada um tem o comentário `// Acréscimo ao diagrama: <motivo>` no código.

| Acréscimo | Motivo |
|---|---|
| `ServicoColecao.adicionar` | UC03, adicionar jogo à coleção |
| `ServicoColecao.buscarDoUsuario` | o item precisa ser do dono; também confere o atraso do empréstimo |
| `ServicoCatalogo`, `ControladorCatalogo` | UC02 e UC11 a UC13 |
| `ControladorAutenticacao` | UC01 |
| `ServicoAutenticacao.buscarPorEmail` e `buscar` | a sessão precisa do usuário e guarda só o id |
| `ServicoEmprestimo.contatosUsados` | fluxo A1 do UC06 (escolher contato já usado) |
| `ServicoEmprestimo.emprestarParaContatoNovo` | UC06 com contato novo numa transação só |
| `ServicoExportacao.exportadorPara` e `ExportadorColecao.tipoConteudo` | o tipo HTTP do arquivo também varia com o formato (OCP) |
| `ItemColecao.getTipoMidia` | substitui o enum TipoMidia removido (P5); só exibir, filtrar e exportar |
| `ItemFisico.getEmprestimoAtivo` | a tela precisa saber com quem o item está |
| `Usuario.administrador`, `tornarAdministrador`, `isAdministrador` | perfil de administrador (UC11 a UC13) |
| `Usuario.definirSenhaHash` | a recuperação de credenciais (UC01) troca a senha |
| `ItemColecaoRepositorio.existeItem` | verificar a RN4 |
| `ItemColecaoRepositorio.existeItemDoJogo` | o UC13 não remove jogo que está em alguma coleção |
| `JogoRepositorio.buscar`, `listarTodos`, `remover` | UC03, UC12 e UC13 localizam o jogo; UC02 lista tudo; UC13 remove |
| `UsuarioRepositorio.buscar` | a sessão guarda só o id do usuário |
| `ControladorProgresso.detalhar` e serviços extras nos controladores | tela de detalhe do item (UC04, UC05, UC06); conferir o dono do item |
| `ServicoColecao.adicionarJogoPessoal`, `trocarCapa`; `Jogo.dono`, `urlCapa`, `ehPessoal`, `podeSerUsadoPor` | UC14, cadastrar jogo pessoal (RN5 revisada) |
| `ServicoColecao.remover`, `ItemColecaoRepositorio.remover`, `ItemColecao.podeSairDaEstante` | UC15, remover jogo da coleção (polimorfismo) |
| `ItemColecao.inicioSessao`, `iniciarSessao`, `encerrarSessao`, `descartarSessao`; `ServicoProgresso.jogarAgora`, `pararDeJogar`; `DadosDoMenu.jogandoAgora` | UC16, cronometrar sessão de jogo ("Jogar agora") |
| `FonteCatalogoExterno`, `ClienteIgdb`, `ServicoBuscaExterna`; `Jogo.idExterno`; `JogoRepositorio.listarPagina`, `contar`, `buscarPorIdExterno` | catálogo completo com a IGDB e em páginas (UC02, UC03, UC11) |
| `PainelEmprestimos`, `RegistroEmprestimo`, `ServicoEmprestimo.montarPainel` | aba Empréstimos (UC06, UC07) |
| `ExportadorPlanilha` | UC10 em planilha do Excel (.xlsx), sem mudar o serviço (OCP) |

## Regras de negócio, onde estão

| Regra | Onde |
|---|---|
| RN1 (conclusão não anterior ao início) | `ItemColecao.validarConclusao`, chamada por `atualizarProgresso` |
| RN2 (status que conta como conclusão) | `StatusProgresso.ehConclusao`, usado em `ServicoEstatisticas` |
| RN3 (um empréstimo ativo por item) | `ItemFisico.emprestar` |
| RN4 (jogo repetido na mesma plataforma e mídia) | `ServicoColecao.adicionar` |
| RN5 revisada (jogo do catálogo ou jogo pessoal do próprio jogador) | `Jogo.podeSerUsadoPor`, chamada por `ServicoColecao.adicionar` |
| RN6 (jogo pessoal sem item é removido junto) | `ServicoColecao.remover` |
| RN7 (um contador "Jogar agora" por jogador) | `ServicoProgresso.verificarOutroJogoLigado` |
| UC15 (item emprestado não sai da estante) | `ItemColecao.podeSairDaEstante`, sobrescrito em `ItemFisico` |
| FE01 do UC03 (jogo não encontrado) | `ServicoColecao.adicionar` |
| FE02 do UC03 (plataforma e tipo de mídia) | `ServicoColecao.adicionar` |
| FE03 do UC03 (jogo já na coleção) | `ServicoColecao.adicionar` |
| FE01 do UC04 (horas negativas) | `ItemColecao.validarHoras` |
| FE02 do UC04 (conclusão antes do início) | `ItemColecao.validarConclusao` |
| FE01 do UC06 (digital não empresta) | `ServicoEmprestimo.comoEmprestavel` |
| FE02 do UC06 (data de devolução prevista) | `ItemFisico.emprestar` |
