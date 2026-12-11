# GameHub

O GameHub é o nosso projeto final de APOO (Análise e Projeto Orientado a Objetos), do 5º período de ADS no IFTM Paracatu.

A ideia surgiu de um problema bem nosso: a gente joga em um monte de lugar (PlayStation, Xbox, Switch, Steam...) e não tinha um lugar só pra ver tudo junto. Quanto tempo jogou cada um, o que já zerou, pra quem emprestou aquele jogo físico que nunca voltou. Aí fizemos o GameHub.

**Pra ver funcionando:** https://gamehub-x67c.onrender.com

O servidor é grátis, então quando ninguém usa ele dorme. Na primeira vez pode demorar quase um minuto pra abrir, é só esperar.

Feito por **Isaac, Pedro e Paulo**, com orientação da professora Jéssica da Silva Guimarães.

## O que dá pra fazer

- Criar conta e entrar (a senha fica guardada criptografada)
- Montar a sua estante com jogos físicos e digitais, de qualquer plataforma
- Procurar jogo no catálogo, que também busca na IGDB, uma base enorme de jogos com capa
- Cadastrar um jogo que não existe em lugar nenhum, só pra você
- Marcar o progresso (Quero jogar, Jogando, Zerado, Platinado...), as horas e dar nota
- Apertar "Jogar agora" e deixar o site contar o tempo sozinho
- Emprestar jogo físico pra alguém e ver quem está atrasado na devolução
- Ver as estatísticas da estante e a Retrospectiva, que é tipo uma retrospectiva de fim de ano, só que dos seus jogos
- Exportar a coleção pra Excel (com uma aba de resumo e gráfico), CSV ou JSON

## Com o que a gente fez

- **Java 21** com **Spring Boot**
- **Thymeleaf** nas telas, com HTML, CSS e um pouco de JavaScript
- **PostgreSQL**, usando **JPA** pra salvar sem escrever SQL na mão
- **BCrypt** pras senhas
- **Apache POI** pra gerar o Excel
- **JUnit 5** nos testes (são 178)
- **Docker** e **Render** pra deixar no ar, com o banco no **Supabase**

## Como rodar na sua máquina

1. Tenha um PostgreSQL ligado, com usuário `gamehub`, senha `gamehub` e um banco chamado `gamehub`.
2. Na pasta do projeto, rode `./mvnw spring-boot:run`.
3. Abra http://localhost:8080.

Na primeira vez o sistema já cria dois usuários pra testar:

| E-mail | Senha | Pra quê |
|---|---|---|
| jogador@gamehub.com | jogador123 | usar como jogador normal |
| admin@gamehub.com | admin123 | mexer no catálogo |

Os testes rodam com `./mvnw test`. O Postgres precisa estar ligado, porque um dos testes sobe o sistema inteiro.

Se quiser usar outro banco, é só definir as variáveis `DB_URL`, `DB_USUARIO` e `DB_SENHA`. No Render a gente também define a `ADMIN_SENHA`, pra senha do admin não ser a padrão.

## Como o código está organizado

A gente seguiu o diagrama de classes que fez na atividade de GRASP e SOLID. Cada pasta é uma camada, e os nomes das classes são os mesmos do diagrama:

```
src/main/java/br/edu/iftm/gamehub/
├── controlador/      recebe os cliques das telas
├── servico/          organiza cada ação (adicionar, emprestar, gerar estatísticas...)
├── repositorio/      interfaces de salvar e buscar
├── dominio/          as classes com as regras do negócio
└── infraestrutura/
    ├── persistencia/      o banco de dados
    ├── exportacao/        Excel, CSV e JSON
    ├── seguranca/         criptografia da senha
    └── catalogoexterno/   a conexão com a IGDB
```

Todo clique faz o mesmo caminho: a tela chama o **controlador**, que chama o **serviço**, que busca os dados pelo **repositório** e pede pras classes do **domínio** fazerem a mudança. As regras ficam no domínio. Por exemplo, quem confere se um jogo já está emprestado é o próprio `ItemFisico`.

## Onde aparece a orientação a objetos

- **Herança:** `ItemColecao` é uma classe abstrata, e `ItemFisico` e `ItemDigital` herdam dela.
- **Interface:** só o `ItemFisico` implementa `Emprestavel`, porque não dá pra emprestar jogo digital.
- **Polimorfismo:** o `podeSairDaEstante()` é sobrescrito no `ItemFisico`, e jogo emprestado não sai da estante.
- **Encapsulamento:** a lista de empréstimos é privada, e só entra empréstimo novo pelo `emprestar()`, que confere as regras antes.
- **Padrão Strategy:** cada formato de exportação é uma classe. Pra criar um formato novo, é só criar outra classe, sem mexer no serviço.
- **DIP:** os serviços dependem de interfaces, e não do banco. Por isso os testes rodam com repositórios falsos.

## As regras de negócio e onde estão no código

| Regra | Onde fica |
|---|---|
| RN1: a data de conclusão não pode ser antes do início | `ItemColecao.validarConclusao` |
| RN2: Zerado e Platinado contam como concluído | `StatusProgresso.ehConclusao` |
| RN3: um jogo só pode ter um empréstimo ativo | `ItemFisico.emprestar` |
| RN4: não pode repetir jogo na mesma plataforma e mídia | `ServicoColecao.adicionar` |
| RN5: o jogo tem que ser do catálogo ou um jogo pessoal seu | `Jogo.podeSerUsadoPor` |
| RN6: jogo pessoal que ninguém mais tem é apagado junto | `ServicoColecao.remover` |
| RN7: só um "Jogar agora" ligado por vez | `ServicoProgresso.verificarOutroJogoLigado` |
| Horas não podem ser negativas | `ItemColecao.validarHoras` |
| A devolução prevista tem que ser depois de hoje | `ItemFisico.emprestar` |

## O que mudou em relação aos diagramas

Durante a implementação apareceram coisas que não estavam nos diagramas das Entregas 1 e 2. As principais:

- **Jogo pessoal (UC14):** nos testes de uso, a gente viu que faltava um jeito de cadastrar um jogo que não está no catálogo.
- **Remover da estante (UC15)** e **Jogar agora (UC16):** também foram pedidos durante os testes.
- **Catálogo com a IGDB:** sem isso, o catálogo ficava muito pequeno.
- **Aba de Empréstimos, Retrospectiva e a aba Resumo no Excel:** viraram partes dos casos de uso que já existiam (UC06, UC08 e UC10).

Quando um método não estava no diagrama, ele tem um comentário `// Acréscimo ao diagrama` no código explicando o motivo. O relatório de rastreabilidade completo está no PDF da entrega final.
