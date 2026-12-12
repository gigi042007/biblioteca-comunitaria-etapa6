# Biblioteca Comunitária — Etapa 6

Projeto Maven para abrir no NetBeans. A etapa prepara as regras do sistema desktop para reutilização em outra interface: os modelos e casos de uso não dependem de Swing nem de JDBC. A interface web indicada no contexto da atividade poderá consumir a camada `application` em uma fase posterior.

## Requisitos

- Java 17 ou superior
- Maven integrado ao NetBeans
- MySQL para executar a consulta real ao banco

## Abrir no NetBeans

Use **File > Open Project** e selecione a pasta que contém este `pom.xml`. O Maven baixa o MySQL Connector/J.

## Autotestes

Execute `br.com.biblioteca.Main` pelo NetBeans. O `main()` roda verificações de cadastro, normalização, empréstimo, rejeição de livro indisponível, validação de campos e devolução usando um repositório em memória, sem precisar de conexão com MySQL.

## MySQL

1. Execute `database/biblioteca_comunitaria.sql` no MySQL Workbench.
2. Copie `src/main/resources/db.properties.example` para `src/main/resources/db.properties`.
3. Preencha usuário, senha e URL locais. `db.properties` é ignorado pelo Git.
4. Execute `br.com.biblioteca.Main` com o argumento `--mysql` para testar a conexão e contar livros.

## Organização

- `domain/model`: entidades imutáveis e invariantes básicas.
- `domain/repository`: contrato de persistência.
- `application`: regras e casos de uso.
- `infrastructure/config`: criação e configuração JDBC.
- `infrastructure/persistence/jdbc`: SQL, mapeamento e transações.

O cadastro de empréstimo e a atualização da disponibilidade do livro são gravados na mesma transação.
