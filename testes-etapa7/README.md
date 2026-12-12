# Projeto de testes JUnit — Etapa 7

Projeto Maven independente de testes para as regras de domínio da Biblioteca Comunitária. Ele usa os modelos existentes em `../src/main/java`, sem duplicar o código de produção nem acessar o MySQL.

## Abrir e executar no NetBeans

1. Abra no NetBeans a pasta `testes-etapa7`, que contém este `pom.xml`.
2. Aguarde o Maven baixar o JUnit.
3. Execute **Test** no projeto ou rode a classe `EmprestimoTest`.

Pelo terminal Maven, dentro desta pasta, o comando é `mvn test`.

## Casos automatizados

- Um empréstimo recém-criado está ativo.
- A devolução encerra o empréstimo e produz um livro disponível, sem alterar o objeto original.
- Uma data de devolução anterior à retirada é rejeitada.
- Uma data prevista anterior à retirada é rejeitada.

Os testes cobrem regras sem dependência de banco, como recomendado na atividade. O plano de testes manual está no arquivo `Plano_de_Testes_Etapa7.pdf`, no pacote da entrega.
