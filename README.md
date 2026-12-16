# Cadastro E-commerce

Projeto prático da disciplina de Domain-Driven Design (DDD) com Java 21, Maven e Swing. O cadastro de usuários é o primeiro passo para a evolução de um e-commerce. Nesta etapa, aplicamos orientação a objetos, encapsulamento, interfaces, coleções, exceções e persistência. A arquitetura será aprofundada progressivamente.

| Branch | Conteúdo |
| --- | --- |
| `main` | CRUD completo em memória com ArrayList, sem banco externo. |
| `feature/identity-jdbc` | Cadastro e listagem com JDBC e MySQL. |
| `feature/identity-jpa` | Cadastro e listagem com Hibernate via JPA e MySQL. |

As branches relacionais partem diretamente da `main`, têm bancos independentes e deixam atualização e exclusão como desafio. A interface gráfica, as validações e o contrato de armazenamento são compartilhados.

## Executar

Abra o `pom.xml` no IntelliJ com JDK 21 e Maven Bundled. Execute `br.com.commerce.Main`. Encerre a aplicação antes de trocar de branch e recarregue o Maven (`clean`, `compile`).

Na `main` não é necessário configurar o MySQL. Nas branches relacionais, siga o procedimento em [MySQL](docs/mysql.md) antes de executar. Não publique senhas.

## Desafio

Implemente `atualizar` e `excluir` na branch escolhida. Preserve o ID na edição, impeça e-mails duplicados, retorne `false` para IDs inexistentes e mantenha as validações e a confirmação de exclusão. Utilize a mesma tela para validar o resultado.

## Testes

Na `main`, `mvn test` executa o contrato completo. Nas branches relacionais, os testes de integração exigem bancos de teste separados e a variável `COMMERCE_TEST_PASSWORD` (veja o guia). `mvn test` valida Create e Read; `mvn -Pdesafio test` inclui Update e Delete, que devem falhar até a conclusão do desafio. Sem a variável de teste, os testes de integração são ignorados.
